package com.house.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.house.common.exception.BusinessException;
import com.house.dao.entity.Favorite;
import com.house.dao.entity.House;
import com.house.dao.mapper.FavoriteMapper;
import com.house.dao.mapper.HouseMapper;
import com.house.dto.response.FavoriteListDTO;
import com.house.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final HouseMapper houseMapper;

    @Override
    public void toggleFavorite(Long houseId, Long userId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getHouseId, houseId);
        Favorite existing = favoriteMapper.selectOne(wrapper);
        if (existing != null) {
            throw new BusinessException("该房源已在收藏中，不能重复收藏");
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setHouseId(houseId);
        favorite.setCreateTime(LocalDateTime.now());
        favoriteMapper.insert(favorite);
    }

    @Override
    public IPage<Favorite> listFavorites(Long userId, int pageNo, int pageSize) {
        Page<Favorite> page = new Page<>(pageNo, pageSize);
        return favoriteMapper.selectPage(page,
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .orderByDesc(Favorite::getCreateTime));
    }

    @Override
    public IPage<FavoriteListDTO> listFavoritesWithHouse(Long userId, int pageNo, int pageSize) {
        Page<Favorite> page = new Page<>(pageNo, pageSize);
        IPage<Favorite> raw = favoriteMapper.selectPage(page,
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .orderByDesc(Favorite::getCreateTime));
        List<FavoriteListDTO> dtos = raw.getRecords().stream().map(f -> {
            FavoriteListDTO dto = new FavoriteListDTO();
            dto.setId(f.getId());
            dto.setHouseId(f.getHouseId());
            dto.setCreateTime(f.getCreateTime());
            House h = houseMapper.selectById(f.getHouseId());
            if (h != null) {
                dto.setTitle(h.getTitle());
                dto.setListingType(h.getListingType());
                dto.setProvince(h.getProvince());
                dto.setCity(h.getCity());
                dto.setDistrict(h.getDistrict());
                dto.setAddress(h.getAddress());
                dto.setPrice(h.getPrice());
                dto.setPriceUnit(h.getPriceUnit());
                dto.setOwnerId(h.getOwnerId());
            }
            return dto;
        }).collect(java.util.stream.Collectors.toList());
        Page<FavoriteListDTO> result = new Page<>(raw.getCurrent(), raw.getSize(), raw.getTotal());
        result.setRecords(dtos);
        return result;
    }

    @Override
    public void removeFavorite(Long favoriteId, Long userId) {
        Favorite f = favoriteMapper.selectById(favoriteId);
        if (f == null || !f.getUserId().equals(userId)) {
            throw new BusinessException("无权删除该收藏");
        }
        favoriteMapper.deleteById(favoriteId);
    }
}

