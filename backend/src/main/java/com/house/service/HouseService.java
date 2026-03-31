package com.house.service;

import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;
import com.house.dao.entity.House;
import com.house.dto.request.HouseQueryDTO;
import com.house.dto.response.AdminHouseListItemDTO;
import com.house.dto.response.HouseDetailDTO;

public interface HouseService {

    Long createHouse(House house, Long ownerId);

    void updateHouse(House house, Long ownerId);

    HouseDetailDTO getHouseDetail(Long id);

    IPage<House> searchHouses(HouseQueryDTO queryDTO);

    IPage<AdminHouseListItemDTO> adminList(HouseQueryDTO queryDTO, Integer status);

    void auditHouse(Long houseId, boolean pass, String comment, Long adminId);

    IPage<House> listOwnerHouses(Long ownerId, int pageNo, int pageSize);

    void offShelf(Long houseId, Long ownerId);

    void deleteHouse(Long houseId, Long ownerId);

    void saveHouseImages(Long houseId, List<String> imageUrls, Long ownerId);

    long countPendingAudit();

    /**
     * 首页推荐：随机抽取已上架房源（租赁/售卖至少各1，最多总计5）。
     */
    List<House> recommendHouses();
}

