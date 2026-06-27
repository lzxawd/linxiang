package com.share.linxiang.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.share.linxiang.common.JwtUtil;
import com.share.linxiang.common.Result;
import com.share.linxiang.entity.BorrowOrder;
import com.share.linxiang.service.BorrowOrderService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class BorrowOrderController {

    private final BorrowOrderService borrowOrderService;
    private final JwtUtil jwtUtil;

    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return jwtUtil.getUserId(token);
    }

    @PostMapping("/apply")
    public Result<Void> apply(HttpServletRequest request, @RequestBody Map<String, Long> body) {
        borrowOrderService.apply(body.get("itemId"), getCurrentUserId(request));
        return Result.success(null);
    }

    @GetMapping("/my")
    public Result<IPage<BorrowOrder>> myOrders(HttpServletRequest request,
                                                @RequestParam(defaultValue = "1") int page,
                                                @RequestParam(defaultValue = "10") int size) {
        return Result.success(borrowOrderService.getMyOrders(getCurrentUserId(request), page, size));
    }

    @GetMapping("/my-publish")
    public Result<IPage<BorrowOrder>> myPublishOrders(HttpServletRequest request,
                                                       @RequestParam(defaultValue = "1") int page,
                                                       @RequestParam(defaultValue = "10") int size) {
        return Result.success(borrowOrderService.getMyPublishOrders(getCurrentUserId(request), page, size));
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(HttpServletRequest request, @PathVariable Long id) {
        borrowOrderService.cancel(id, getCurrentUserId(request));
        return Result.success(null);
    }

    @PutMapping("/{id}/agree")
    public Result<Void> agree(HttpServletRequest request, @PathVariable Long id) {
        borrowOrderService.agree(id, getCurrentUserId(request));
        return Result.success(null);
    }

    @PutMapping("/{id}/reject")
    public Result<Void> reject(HttpServletRequest request, @PathVariable Long id) {
        borrowOrderService.reject(id, getCurrentUserId(request));
        return Result.success(null);
    }

    @PutMapping("/{id}/return")
    public Result<Void> confirmReturn(HttpServletRequest request, @PathVariable Long id) {
        borrowOrderService.confirmReturn(id, getCurrentUserId(request));
        return Result.success(null);
    }
}
