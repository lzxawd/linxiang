package com.share.linxiang.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.share.linxiang.common.Result;
import com.share.linxiang.entity.BorrowOrder;
import com.share.linxiang.mapper.BorrowOrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/order")
@RequiredArgsConstructor
public class AdminOrderController {

    private final BorrowOrderMapper borrowOrderMapper;

    @GetMapping
    public Result<IPage<BorrowOrder>> getOrderList(@RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "10") int size,
                                                    @RequestParam(required = false) Integer status) {
        Page<BorrowOrder> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<BorrowOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(BorrowOrder::getStatus, status);
        }
        wrapper.orderByDesc(BorrowOrder::getId);
        return Result.success(borrowOrderMapper.selectPage(pageParam, wrapper));
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        BorrowOrder order = borrowOrderMapper.selectById(id);
        if (order != null) {
            order.setStatus(body.get("status"));
            borrowOrderMapper.updateById(order);
        }
        return Result.success(null);
    }
}
