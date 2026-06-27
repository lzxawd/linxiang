package com.share.linxiang.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.share.linxiang.common.Result;
import com.share.linxiang.entity.*;
import com.share.linxiang.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/stat")
@RequiredArgsConstructor
public class AdminStatController {

    private final UserMapper userMapper;
    private final ItemMapper itemMapper;
    private final BorrowOrderMapper borrowOrderMapper;
    private final CategoryMapper categoryMapper;

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Map<String, Object> result = new HashMap<>();

        // 1. 用户总数
        Long userCount = userMapper.selectCount(null);
        result.put("userCount", userCount);

        // 2. 物品分类占比
        List<Category> categories = categoryMapper.selectList(null);
        List<Map<String, Object>> categoryStats = new ArrayList<>();
        for (Category cat : categories) {
            Long count = itemMapper.selectCount(
                    new LambdaQueryWrapper<Item>().eq(Item::getCategoryId, cat.getId()));
            Map<String, Object> stat = new HashMap<>();
            stat.put("name", cat.getCategoryName());
            stat.put("value", count);
            categoryStats.add(stat);
        }
        result.put("categoryStats", categoryStats);

        // 3. 订单状态统计
        Long[] orderStatusCounts = new Long[5];
        for (int i = 0; i < 5; i++) {
            final int status = i;
            orderStatusCounts[i] = borrowOrderMapper.selectCount(
                    new LambdaQueryWrapper<BorrowOrder>().eq(BorrowOrder::getStatus, status));
        }
        Map<String, Long> orderStats = new LinkedHashMap<>();
        orderStats.put("申请中", orderStatusCounts[0]);
        orderStats.put("已同意", orderStatusCounts[1]);
        orderStats.put("借用中", orderStatusCounts[2]);
        orderStats.put("已归还", orderStatusCounts[3]);
        orderStats.put("已取消", orderStatusCounts[4]);
        result.put("orderStats", orderStats);

        // 4. 信用积分排行 Top 20
        List<User> topUsers = userMapper.selectList(
                new LambdaQueryWrapper<User>().orderByDesc(User::getCreditScore).last("LIMIT 20"));
        List<Map<String, Object>> creditRank = topUsers.stream().map(u -> {
            Map<String, Object> m = new HashMap<>();
            m.put("nickname", u.getNickname());
            m.put("creditScore", u.getCreditScore());
            return m;
        }).collect(Collectors.toList());
        result.put("creditRank", creditRank);

        return Result.success(result);
    }
}
