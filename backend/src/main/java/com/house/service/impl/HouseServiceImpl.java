package com.house.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.house.common.constant.HouseStatus;
import com.house.common.exception.BusinessException;
import com.house.dao.entity.House;
import com.house.dao.entity.HouseAudit;
import com.house.dao.entity.HouseImage;
import com.house.dao.entity.User;
import com.house.dao.entity.Order;
import com.house.dao.entity.Contract;
import com.house.dao.entity.Appointment;
import com.house.dao.entity.Favorite;
import com.house.dao.mapper.HouseAuditMapper;
import com.house.dao.mapper.HouseImageMapper;
import com.house.dao.mapper.HouseMapper;
import com.house.dao.mapper.UserMapper;
import com.house.dao.mapper.OrderMapper;
import com.house.dao.mapper.ContractMapper;
import com.house.dao.mapper.AppointmentMapper;
import com.house.dao.mapper.FavoriteMapper;
import com.house.dto.request.HouseQueryDTO;
import com.house.dto.response.AdminHouseListItemDTO;
import com.house.dto.response.HouseDetailDTO;
import com.house.service.HouseService;
import com.house.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HouseServiceImpl implements HouseService {

    private final HouseMapper houseMapper;
    private final HouseImageMapper houseImageMapper;
    private final HouseAuditMapper houseAuditMapper;
    private final UserMapper userMapper;
    private final OrderMapper orderMapper;
    private final ContractMapper contractMapper;
    private final AppointmentMapper appointmentMapper;
    private final FavoriteMapper favoriteMapper;
    private final MessageService messageService;

    @Override
    public Long createHouse(House house, Long ownerId) {
        house.setOwnerId(ownerId);
        if (house.getProvince() == null) {
            house.setProvince("");
        }
        house.setStatus(HouseStatus.PENDING);
        house.setCollectCount(0);
        house.setCreateTime(LocalDateTime.now());
        house.setUpdateTime(LocalDateTime.now());
        houseMapper.insert(house);
        return house.getId();
    }

    @Override
    public void updateHouse(House house, Long ownerId) {
        House db = houseMapper.selectById(house.getId());
        if (db == null || !db.getOwnerId().equals(ownerId)) {
            throw new BusinessException("无权编辑该房源");
        }
        // 已上架的房源编辑后变为待审核
        if (HouseStatus.ON_SHELF == db.getStatus()) {
            house.setStatus(HouseStatus.PENDING);
        } else {
            house.setStatus(db.getStatus());
        }
        house.setCollectCount(db.getCollectCount());
        house.setCreateTime(db.getCreateTime());
        house.setOwnerId(db.getOwnerId());
        house.setUpdateTime(LocalDateTime.now());
        houseMapper.updateById(house);
    }

    @Override
    public void offShelf(Long houseId, Long ownerId) {
        House db = houseMapper.selectById(houseId);
        if (db == null || !db.getOwnerId().equals(ownerId)) {
            throw new BusinessException("无权操作该房源");
        }
        if (HouseStatus.ON_SHELF != db.getStatus()) {
            throw new BusinessException("仅已上架房源可下架");
        }
        db.setStatus(HouseStatus.OFF_SHELF);
        db.setUpdateTime(LocalDateTime.now());
        houseMapper.updateById(db);
    }

    @Override
    @Transactional
    public void deleteHouse(Long houseId, Long ownerId) {
        House db = houseMapper.selectById(houseId);
        if (db == null || !db.getOwnerId().equals(ownerId)) {
            throw new BusinessException("无权删除该房源");
        }
        int status = db.getStatus() != null ? db.getStatus() : 0;
        if (status != HouseStatus.OFF_SHELF && status != HouseStatus.RENTED && status != HouseStatus.SOLD) {
            throw new BusinessException("仅已下架、已租或已售的房源可删除");
        }
        // 为避免外键约束导致 500，按依赖顺序清理关联数据
        // contract.house_id -> house.id；contract.order_id -> order.id；order.house_id -> house.id
        contractMapper.delete(new LambdaQueryWrapper<Contract>().eq(Contract::getHouseId, houseId));
        orderMapper.delete(new LambdaQueryWrapper<Order>().eq(Order::getHouseId, houseId));
        // 预约、收藏、审核、图片
        appointmentMapper.delete(new LambdaQueryWrapper<Appointment>().eq(Appointment::getHouseId, houseId));
        favoriteMapper.delete(new LambdaQueryWrapper<Favorite>().eq(Favorite::getHouseId, houseId));
        houseAuditMapper.delete(new LambdaQueryWrapper<HouseAudit>().eq(HouseAudit::getHouseId, houseId));
        houseImageMapper.delete(new LambdaQueryWrapper<HouseImage>().eq(HouseImage::getHouseId, houseId));

        houseMapper.deleteById(houseId);
    }

    @Override
    public void saveHouseImages(Long houseId, List<String> imageUrls, Long ownerId) {
        if (imageUrls == null || imageUrls.isEmpty()) return;
        House db = houseMapper.selectById(houseId);
        if (db == null || !db.getOwnerId().equals(ownerId)) {
            throw new BusinessException("无权操作该房源");
        }
        houseImageMapper.delete(new LambdaQueryWrapper<HouseImage>().eq(HouseImage::getHouseId, houseId));
        for (int i = 0; i < imageUrls.size(); i++) {
            HouseImage img = new HouseImage();
            img.setHouseId(houseId);
            img.setImageUrl(imageUrls.get(i));
            img.setIsMain(i == 0 ? 1 : 0);
            img.setSortOrder(i);
            houseImageMapper.insert(img);
        }
    }

    @Override
    public HouseDetailDTO getHouseDetail(Long id) {
        House house = houseMapper.selectById(id);
        if (house == null) {
            throw new BusinessException("房源不存在");
        }
        List<HouseImage> images = houseImageMapper.selectList(
                new LambdaQueryWrapper<HouseImage>().eq(HouseImage::getHouseId, id));
        HouseDetailDTO dto = new HouseDetailDTO();
        BeanUtils.copyProperties(house, dto);
        dto.setImages(images);
        return dto;
    }

    @Override
    public IPage<House> searchHouses(HouseQueryDTO queryDTO) {
        Page<House> page = new Page<>(queryDTO.getPageNo(), queryDTO.getPageSize());
        LambdaQueryWrapper<House> wrapper = new LambdaQueryWrapper<>();
        // 只展示已上架房源
        wrapper.eq(House::getStatus, HouseStatus.ON_SHELF);
        if (queryDTO.getListingType() != null) {
            wrapper.eq(House::getListingType, queryDTO.getListingType());
        }
        if (StringUtils.hasText(queryDTO.getProvince())) {
            wrapper.eq(House::getProvince, queryDTO.getProvince());
        }
        if (StringUtils.hasText(queryDTO.getCity())) {
            wrapper.eq(House::getCity, queryDTO.getCity());
        }
        if (StringUtils.hasText(queryDTO.getDistrict())) {
            wrapper.eq(House::getDistrict, queryDTO.getDistrict());
        }
        if (StringUtils.hasText(queryDTO.getHouseType())) {
            // 兼容“一室/二室”等前缀筛选
            wrapper.likeRight(House::getHouseType, queryDTO.getHouseType());
        }
        if (queryDTO.getMinArea() != null) {
            wrapper.ge(House::getArea, queryDTO.getMinArea());
        }
        if (queryDTO.getMaxArea() != null) {
            wrapper.le(House::getArea, queryDTO.getMaxArea());
        }
        if (queryDTO.getMinPrice() != null) {
            wrapper.ge(House::getPrice, queryDTO.getMinPrice());
        }
        if (queryDTO.getMaxPrice() != null) {
            wrapper.le(House::getPrice, queryDTO.getMaxPrice());
        }
        if (StringUtils.hasText(queryDTO.getKeyword())) {
            wrapper.and(w -> w.like(House::getTitle, queryDTO.getKeyword())
                    .or().like(House::getDescription, queryDTO.getKeyword()));
        }

        if (StringUtils.hasText(queryDTO.getRentMode())) {
            wrapper.eq(House::getRentMode, queryDTO.getRentMode());
        }
        if (StringUtils.hasText(queryDTO.getDecoration())) {
            wrapper.eq(House::getDecoration, queryDTO.getDecoration());
        }
        if (StringUtils.hasText(queryDTO.getFloorLevel())) {
            wrapper.eq(House::getFloorLevel, queryDTO.getFloorLevel());
        }
        if (StringUtils.hasText(queryDTO.getOrientation())) {
            wrapper.eq(House::getOrientation, queryDTO.getOrientation());
        }
        if (StringUtils.hasText(queryDTO.getAmenities())) {
            // 逗号分隔的标签，逐个 like 匹配
            String[] parts = queryDTO.getAmenities().split(",");
            for (String p : parts) {
                String t = p == null ? "" : p.trim();
                if (!t.isEmpty()) {
                    wrapper.like(House::getAmenities, t);
                }
            }
        }
        wrapper.orderByDesc(House::getCreateTime);
        IPage<House> housePage = houseMapper.selectPage(page, wrapper);
        // 补主图（不落库字段）
        List<House> records = housePage.getRecords();
        if (records != null && !records.isEmpty()) {
            List<Long> ids = records.stream().map(House::getId).toList();
            List<HouseImage> mains = houseImageMapper.selectList(
                    new LambdaQueryWrapper<HouseImage>()
                            .in(HouseImage::getHouseId, ids)
                            .eq(HouseImage::getIsMain, 1));
            Map<Long, String> mainMap = new HashMap<>();
            for (HouseImage img : mains) {
                if (img.getHouseId() != null && !mainMap.containsKey(img.getHouseId())) {
                    mainMap.put(img.getHouseId(), img.getImageUrl());
                }
            }
            for (House h : records) {
                h.setMainImageUrl(mainMap.get(h.getId()));
            }
        }
        return housePage;
    }

    @Override
    public IPage<AdminHouseListItemDTO> adminList(HouseQueryDTO queryDTO, Integer status) {
        Page<House> page = new Page<>(queryDTO.getPageNo(), queryDTO.getPageSize());
        LambdaQueryWrapper<House> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(House::getStatus, status);
        }
        wrapper.orderByDesc(House::getCreateTime);
        IPage<House> housePage = houseMapper.selectPage(page, wrapper);

        List<House> records = housePage.getRecords();
        if (records == null || records.isEmpty()) {
            Page<AdminHouseListItemDTO> out = new Page<>(housePage.getCurrent(), housePage.getSize(), housePage.getTotal());
            out.setRecords(Collections.emptyList());
            return out;
        }

        Set<Long> ownerIds = records.stream()
                .map(House::getOwnerId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());

        Map<Long, String> ownerUsernameMap = ownerIds.isEmpty()
                ? Collections.emptyMap()
                : userMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                        .select(User::getId, User::getUsername)
                        .in(User::getId, ownerIds))
                .stream()
                .collect(Collectors.toMap(User::getId, u -> u.getUsername() == null ? "" : u.getUsername(), (a, b) -> a));

        List<AdminHouseListItemDTO> outRecords = records.stream().map(h -> {
            AdminHouseListItemDTO dto = new AdminHouseListItemDTO();
            dto.setId(h.getId());
            dto.setHouseId(h.getId());
            dto.setOwnerUsername(ownerUsernameMap.getOrDefault(h.getOwnerId(), ""));
            dto.setListingType(h.getListingType());
            dto.setStatus(h.getStatus());
            return dto;
        }).toList();

        Page<AdminHouseListItemDTO> out = new Page<>(housePage.getCurrent(), housePage.getSize(), housePage.getTotal());
        out.setRecords(outRecords);
        return out;
    }

    @Override
    public void auditHouse(Long houseId, boolean pass, String comment, Long adminId) {
        House house = houseMapper.selectById(houseId);
        if (house == null) {
            throw new BusinessException("房源不存在");
        }
        house.setStatus(pass ? HouseStatus.ON_SHELF : HouseStatus.OFF_SHELF);
        houseMapper.updateById(house);

        HouseAudit audit = new HouseAudit();
        audit.setHouseId(houseId);
        audit.setAuditorId(adminId);
        audit.setAuditStatus(pass ? 1 : 2);
        audit.setAuditComment(comment);
        audit.setAuditTime(LocalDateTime.now());
        houseAuditMapper.insert(audit);

        // 发送系统消息给房东
        String title = pass ? "房源审核通过" : "房源审核未通过";
        String content = pass
                ? "您发布的房源【" + house.getTitle() + "】已通过审核。"
                : "您发布的房源【" + house.getTitle() + "】未通过审核，原因：" + (comment == null ? "无" : comment);
        messageService.sendMessage(house.getOwnerId(), 1, title, content, houseId, "HOUSE");
    }

    @Override
    public IPage<House> listOwnerHouses(Long ownerId, int pageNo, int pageSize) {
        Page<House> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<House> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(House::getOwnerId, ownerId);
        // 状态排序：已上架(2) 在前，其次待审核(1)，最后未通过/下架(3)
        wrapper.last("ORDER BY CASE status WHEN 2 THEN 1 WHEN 1 THEN 2 WHEN 3 THEN 3 ELSE 4 END, create_time DESC");
        IPage<House> housePage = houseMapper.selectPage(page, wrapper);

        // 补主图（不落库字段），用于“房源管理列表”展示
        List<House> records = housePage.getRecords();
        if (records != null && !records.isEmpty()) {
            List<Long> ids = records.stream().map(House::getId).toList();
            List<HouseImage> mains = houseImageMapper.selectList(
                    new LambdaQueryWrapper<HouseImage>()
                            .in(HouseImage::getHouseId, ids)
                            .eq(HouseImage::getIsMain, 1));
            Map<Long, String> mainMap = new HashMap<>();
            for (HouseImage img : mains) {
                if (img.getHouseId() != null && !mainMap.containsKey(img.getHouseId())) {
                    mainMap.put(img.getHouseId(), img.getImageUrl());
                }
            }
            for (House h : records) {
                h.setMainImageUrl(mainMap.get(h.getId()));
            }
        }

        return housePage;
    }

    @Override
    public long countPendingAudit() {
        Long count = houseMapper.selectCount(new LambdaQueryWrapper<House>()
                .eq(House::getStatus, HouseStatus.PENDING));
        return count == null ? 0 : count;
    }

    @Override
    public List<House> recommendHouses() {
        // 先准备“租赁/售卖”的候选池（已上架）
        LambdaQueryWrapper<House> rentWrapper = new LambdaQueryWrapper<>();
        rentWrapper.eq(House::getStatus, HouseStatus.ON_SHELF)
                .eq(House::getListingType, 1)
                .orderByDesc(House::getCreateTime)
                .last("LIMIT 100");

        LambdaQueryWrapper<House> saleWrapper = new LambdaQueryWrapper<>();
        saleWrapper.eq(House::getStatus, HouseStatus.ON_SHELF)
                .eq(House::getListingType, 2)
                .orderByDesc(House::getCreateTime)
                .last("LIMIT 100");

        List<House> rentCandidates = houseMapper.selectList(rentWrapper);
        List<House> saleCandidates = houseMapper.selectList(saleWrapper);

        if ((rentCandidates == null || rentCandidates.isEmpty()) && (saleCandidates == null || saleCandidates.isEmpty())) {
            return Collections.emptyList();
        }
        if (rentCandidates == null) rentCandidates = new ArrayList<>();
        if (saleCandidates == null) saleCandidates = new ArrayList<>();

        // 只从“有主图(isMain=1)”的房源中抽取
        List<Long> candidateIds = new ArrayList<>();
        for (House h : rentCandidates) {
            if (h.getId() != null) candidateIds.add(h.getId());
        }
        for (House h : saleCandidates) {
            if (h.getId() != null) candidateIds.add(h.getId());
        }

        if (candidateIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<HouseImage> mains = houseImageMapper.selectList(
                new LambdaQueryWrapper<HouseImage>()
                        .in(HouseImage::getHouseId, candidateIds)
                        .eq(HouseImage::getIsMain, 1));

        Map<Long, String> mainMap = new HashMap<>();
        for (HouseImage img : mains) {
            if (img.getHouseId() != null && !mainMap.containsKey(img.getHouseId())) {
                mainMap.put(img.getHouseId(), img.getImageUrl());
            }
        }

        // 过滤掉没有主图的候选房源
        List<House> filteredRent = rentCandidates.stream()
                .filter(h -> h.getId() != null && mainMap.containsKey(h.getId()))
                .collect(Collectors.toList());
        List<House> filteredSale = saleCandidates.stream()
                .filter(h -> h.getId() != null && mainMap.containsKey(h.getId()))
                .collect(Collectors.toList());

        if (filteredRent.isEmpty() && filteredSale.isEmpty()) {
            return Collections.emptyList();
        }

        // 随机抽取
        Collections.shuffle(filteredRent);
        Collections.shuffle(filteredSale);

        List<House> result = new ArrayList<>();

        // 尽量满足“至少各1条”（若某一类为空，则只能用另一类补足）
        if (!filteredRent.isEmpty()) {
            result.add(filteredRent.remove(0));
        }
        if (!filteredSale.isEmpty() && result.size() < 2) {
            result.add(filteredSale.remove(0));
        } else if (filteredSale.isEmpty() && !filteredRent.isEmpty() && result.size() < 2) {
            result.add(filteredRent.remove(0));
        }

        while (result.size() < 5) {
            if (!filteredRent.isEmpty()) {
                result.add(filteredRent.remove(0));
                if (result.size() >= 5) break;
            }
            if (!filteredSale.isEmpty()) {
                result.add(filteredSale.remove(0));
                if (result.size() >= 5) break;
            }
            if (filteredRent.isEmpty() && filteredSale.isEmpty()) break;
        }

        // 补主图（不落库字段）
        for (House h : result) {
            if (h.getId() != null) {
                h.setMainImageUrl(mainMap.get(h.getId()));
            }
        }

        return result;
    }
}

