package com.house.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.house.dao.entity.Favorite;
import com.house.dto.response.FavoriteListDTO;

public interface FavoriteService {

    void toggleFavorite(Long houseId, Long userId);

    IPage<Favorite> listFavorites(Long userId, int pageNo, int pageSize);

    IPage<FavoriteListDTO> listFavoritesWithHouse(Long userId, int pageNo, int pageSize);

    void removeFavorite(Long favoriteId, Long userId);
}

