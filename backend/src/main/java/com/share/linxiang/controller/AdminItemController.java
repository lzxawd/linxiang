package com.share.linxiang.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.share.linxiang.common.Result;
import com.share.linxiang.entity.Category;
import com.share.linxiang.entity.Item;
import com.share.linxiang.mapper.CategoryMapper;
import com.share.linxiang.mapper.ItemMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminItemController {

    private final ItemMapper itemMapper;
    private final CategoryMapper categoryMapper;

    @GetMapping("/item")
    public Result<IPage<Item>> getItemList(@RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size,
                                            @RequestParam(required = false) Integer status) {
        Page<Item> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Item> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Item::getStatus, status);
        }
        wrapper.orderByDesc(Item::getCreateTime);
        return Result.success(itemMapper.selectPage(pageParam, wrapper));
    }

    @PutMapping("/item/{id}/audit")
    public Result<Void> auditItem(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Item item = itemMapper.selectById(id);
        if (item != null) {
            item.setStatus(body.get("status")); // 1=通过, 3=不通过(下架)
            itemMapper.updateById(item);
        }
        return Result.success(null);
    }

    @PutMapping("/item/{id}/off")
    public Result<Void> offItem(@PathVariable Long id) {
        Item item = itemMapper.selectById(id);
        if (item != null) {
            item.setStatus(3);
            itemMapper.updateById(item);
        }
        return Result.success(null);
    }

    @PutMapping("/item/{id}")
    public Result<Void> editItem(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Item item = itemMapper.selectById(id);
        if (item != null) {
            item.setTitle((String) body.get("title"));
            item.setCategoryId(Long.valueOf(body.get("categoryId").toString()));
            item.setDescription((String) body.get("description"));
            item.setImageUrl((String) body.get("imageUrl"));
            item.setDeposit(new BigDecimal(body.get("deposit").toString()));
            itemMapper.updateById(item);
        }
        return Result.success(null);
    }

    // ===== 分类管理 =====

    @GetMapping("/category")
    public Result<List<Category>> getCategories() {
        return Result.success(categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort)));
    }

    @PostMapping("/category")
    public Result<Void> addCategory(@RequestBody Category category) {
        categoryMapper.insert(category);
        return Result.success(null);
    }

    @PutMapping("/category/{id}")
    public Result<Void> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        categoryMapper.updateById(category);
        return Result.success(null);
    }

    @DeleteMapping("/category/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryMapper.deleteById(id);
        return Result.success(null);
    }
}
