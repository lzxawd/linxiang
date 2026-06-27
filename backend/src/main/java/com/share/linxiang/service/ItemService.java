package com.share.linxiang.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.share.linxiang.entity.Item;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface ItemService {
    List<Item> getHomeRecommended(int limit);
    IPage<Item> getByCategory(int page, int size, Long categoryId);
    IPage<Item> search(int page, int size, String keyword);
    Map<String, Object> getDetail(Long id);
    void publish(Long userId, String title, Long categoryId, String description, String imageUrl, BigDecimal deposit);
    List<Item> getMyPublish(Long userId, int page, int size);
    void updateItem(Long userId, Long itemId, String title, Long categoryId, String description, String imageUrl, BigDecimal deposit);
    void offShelf(Long userId, Long itemId);
}
