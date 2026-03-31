package com.house.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.house.common.response.ApiResponse;
import com.house.dao.entity.House;
import com.house.dto.request.HouseQueryDTO;
import com.house.dto.response.AdminHouseListItemDTO;
import com.house.dto.response.HouseDetailDTO;
import com.house.service.HouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/houses")
@Validated
@RequiredArgsConstructor
public class HouseController {

    private final HouseService houseService;

    @PostMapping
    public ApiResponse<Long> create(@RequestBody House house, HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("currentUserId");
        Long id = houseService.createHouse(house, ownerId);
        return ApiResponse.success(id);
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id,
                                    @RequestBody House house,
                                    HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("currentUserId");
        house.setId(id);
        houseService.updateHouse(house, ownerId);
        return ApiResponse.success();
    }

    @GetMapping("/{id}")
    public ApiResponse<HouseDetailDTO> detail(@PathVariable Long id) {
        return ApiResponse.success(houseService.getHouseDetail(id));
    }

    @PostMapping("/search")
    public ApiResponse<IPage<House>> search(@RequestBody HouseQueryDTO queryDTO) {
        return ApiResponse.success(houseService.searchHouses(queryDTO));
    }

    @GetMapping("/my")
    public ApiResponse<IPage<House>> myHouses(@RequestParam(defaultValue = "1") int pageNo,
                                              @RequestParam(defaultValue = "10") int pageSize,
                                              HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("currentUserId");
        return ApiResponse.success(houseService.listOwnerHouses(ownerId, pageNo, pageSize));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/list")
    public ApiResponse<IPage<AdminHouseListItemDTO>> adminList(@RequestParam(required = false) Integer status,
                                                               @RequestParam(defaultValue = "1") int pageNo,
                                                               @RequestParam(defaultValue = "10") int pageSize) {
        HouseQueryDTO dto = new HouseQueryDTO();
        dto.setPageNo(pageNo);
        dto.setPageSize(pageSize);
        return ApiResponse.success(houseService.adminList(dto, status));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/pending-count")
    public ApiResponse<Long> pendingCount() {
        return ApiResponse.success(houseService.countPendingAudit());
    }

    @PutMapping("/{id}/images")
    public ApiResponse<Void> updateImages(@PathVariable Long id,
                                          @RequestBody java.util.List<String> imageUrls,
                                          HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("currentUserId");
        houseService.saveHouseImages(id, imageUrls, ownerId);
        return ApiResponse.success();
    }

    @PostMapping("/{id}/off-shelf")
    public ApiResponse<Void> offShelf(@PathVariable Long id, HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("currentUserId");
        houseService.offShelf(id, ownerId);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("currentUserId");
        houseService.deleteHouse(id, ownerId);
        return ApiResponse.success();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/audit")
    public ApiResponse<Void> audit(@PathVariable Long id,
                                   @RequestParam boolean pass,
                                   @RequestParam(required = false) String comment,
                                   HttpServletRequest request) {
        Long adminId = (Long) request.getAttribute("currentUserId");
        houseService.auditHouse(id, pass, comment, adminId);
        return ApiResponse.success();
    }

    @GetMapping("/recommend")
    public ApiResponse<java.util.List<House>> recommend() {
        return ApiResponse.success(houseService.recommendHouses());
    }
}
