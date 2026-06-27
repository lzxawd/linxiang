package com.share.linxiang.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.share.linxiang.common.JwtUtil;
import com.share.linxiang.common.Result;
import com.share.linxiang.entity.Message;
import com.share.linxiang.service.MessageService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/message")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    private final JwtUtil jwtUtil;

    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return jwtUtil.getUserId(token);
    }

    @GetMapping
    public Result<IPage<Message>> getMessages(HttpServletRequest request,
                                               @RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "10") int size) {
        return Result.success(messageService.getMessages(getCurrentUserId(request), page, size));
    }

    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(HttpServletRequest request, @PathVariable Long id) {
        messageService.markAsRead(id, getCurrentUserId(request));
        return Result.success(null);
    }

    @PutMapping("/read-all")
    public Result<Void> markAllAsRead(HttpServletRequest request) {
        messageService.markAllAsRead(getCurrentUserId(request));
        return Result.success(null);
    }
}
