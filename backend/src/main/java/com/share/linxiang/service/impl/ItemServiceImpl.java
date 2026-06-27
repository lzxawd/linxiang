package com.share.linxiang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.share.linxiang.common.BusinessException;
import com.share.linxiang.entity.Category;
import com.share.linxiang.entity.Item;
import com.share.linxiang.entity.User;
import com.share.linxiang.mapper.CategoryMapper;
import com.share.linxiang.mapper.ItemMapper;
import com.share.linxiang.mapper.UserMapper;
import com.share.linxiang.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {

    private final ItemMapper itemMapper;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;

    @Override
    public List<Item> getHomeRecommended(int limit) {
        return itemMapper.selectLatestAvailable(limit);
    }

    @Override
    public IPage<Item> getByCategory(int page, int size, Long categoryId) {
        Page<Item> p = new Page<>(page, size);
        return itemMapper.selectByCategory(p, categoryId);
    }

    @Override
    public IPage<Item> search(int page, int size, String keyword) {
        Page<Item> p = new Page<>(page, size);
        return itemMapper.searchByKeyword(p, keyword);
    }

    @Override
    public Map<String, Object> getDetail(Long id) {
        Item item = itemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException("物品不存在");
        }

        User owner = userMapper.selectById(item.getOwnerId());
        Category category = categoryMapper.selectById(item.getCategoryId());

        Map<String, Object> result = new HashMap<>();
        result.put("item", item);
        result.put("ownerNickname", owner != null ? owner.getNickname() : null);
        result.put("categoryName", category != null ? category.getCategoryName() : null);
        return result;
    }

    @Override
    public void publish(Long userId, String title, Long categoryId, String description, String imageUrl, BigDecimal deposit) {
        Item item = new Item();
        item.setTitle(title);
        item.setCategoryId(categoryId);
        item.setDescription(description);
        item.setImageUrl(imageUrl);
        item.setDeposit(deposit);
        item.setOwnerId(userId);
        item.setStatus(0);
        itemMapper.insert(item);
    }

    @Override
    public List<Item> getMyPublish(Long userId, int page, int size) {
        LambdaQueryWrapper<Item> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Item::getOwnerId, userId)
               .orderByDesc(Item::getCreateTime);
        Page<Item> p = new Page<>(page, size);
        return itemMapper.selectPage(p, wrapper).getRecords();
    }

    @Override
    public void updateItem(Long userId, Long itemId, String title, Long categoryId, String description, String imageUrl, BigDecimal deposit) {
        Item item = itemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException("物品不存在");
        }
        if (!item.getOwnerId().equals(userId)) {
            throw new BusinessException("无权修改该物品");
        }
        if (title != null) {
            item.setTitle(title);
        }
        if (categoryId != null) {
            item.setCategoryId(categoryId);
        }
        if (description != null) {
            item.setDescription(description);
        }
        if (imageUrl != null) {
            item.setImageUrl(imageUrl);
        }
        if (deposit != null) {
            item.setDeposit(deposit);
        }
        itemMapper.updateById(item);
    }

    @Override
    public void offShelf(Long userId, Long itemId) {
        Item item = itemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException("物品不存在");
        }
        if (!item.getOwnerId().equals(userId)) {
            throw new BusinessException("无权下架该物品");
        }
        item.setStatus(3);
        itemMapper.updateById(item);
    }
}
