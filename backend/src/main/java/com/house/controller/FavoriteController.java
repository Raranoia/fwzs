package com.house.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.house.common.response.ApiResponse;
import com.house.dao.entity.Favorite;
import com.house.dto.response.FavoriteListDTO;
import com.house.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping("/{houseId}/toggle")
    public ApiResponse<Void> toggle(@PathVariable Long houseId,
                                    HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        favoriteService.toggleFavorite(houseId, userId);
        return ApiResponse.success();
    }

    @GetMapping("/my")
    public ApiResponse<IPage<FavoriteListDTO>> myFavorites(@RequestParam(defaultValue = "1") int pageNo,
                                                           @RequestParam(defaultValue = "10") int pageSize,
                                                           HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        IPage<FavoriteListDTO> page = favoriteService.listFavoritesWithHouse(userId, pageNo, pageSize);
        return ApiResponse.success(page);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        favoriteService.removeFavorite(id, userId);
        return ApiResponse.success();
    }
}

