package com.share.linxiang.service;

import com.share.linxiang.entity.Favorite;
import java.util.List;

public interface FavoriteService {
    void addFavorite(Long userId, Long itemId);
    void removeFavorite(Long userId, Long itemId);
    List<Favorite> getMyFavorites(Long userId);
    boolean isFavorite(Long userId, Long itemId);
}
