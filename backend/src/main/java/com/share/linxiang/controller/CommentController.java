package com.share.linxiang.controller;

import com.share.linxiang.common.JwtUtil;
import com.share.linxiang.common.Result;
import com.share.linxiang.entity.Comment;
import com.share.linxiang.service.CommentService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comment")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;
    private final JwtUtil jwtUtil;

    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization").substring(7);
        return jwtUtil.getUserId(token);
    }

    @PostMapping
    public Result<Void> addComment(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        Long orderId = Long.valueOf(body.get("orderId").toString());
        Integer score = Integer.valueOf(body.get("score").toString());
        String content = (String) body.get("content");
        commentService.addComment(getCurrentUserId(request), orderId, score, content);
        return Result.success(null);
    }

    @GetMapping("/item/{itemId}")
    public Result<List<Comment>> getItemComments(@PathVariable Long itemId) {
        return Result.success(commentService.getItemComments(itemId));
    }
}
