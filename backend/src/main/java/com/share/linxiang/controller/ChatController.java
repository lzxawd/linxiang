package com.share.linxiang.controller;

import com.share.linxiang.common.JwtUtil;
import com.share.linxiang.common.Result;
import com.share.linxiang.service.ChatService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final JwtUtil jwtUtil;

    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return jwtUtil.getUserId(token);
    }

    @PostMapping("/send")
    public Result<Void> sendMessage(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        Long orderId = Long.valueOf(body.get("orderId").toString());
        String content = (String) body.get("content");
        chatService.sendMessage(getCurrentUserId(request), orderId, content);
        return Result.success("发送成功", null);
    }

    @GetMapping("/{orderId}")
    public Result<List<Map<String, Object>>> getMessages(HttpServletRequest request, @PathVariable Long orderId) {
        return Result.success(chatService.getMessages(getCurrentUserId(request), orderId));
    }

    @GetMapping("/conversations")
    public Result<List<Map<String, Object>>> getConversations(HttpServletRequest request) {
        return Result.success(chatService.getConversations(getCurrentUserId(request)));
    }

    @GetMapping("/unread-count")
    public Result<Map<String, Object>> getUnreadCount(HttpServletRequest request) {
        return Result.success(chatService.getUnreadCount(getCurrentUserId(request)));
    }
}
