package com.share.linxiang.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.share.linxiang.common.Result;
import com.share.linxiang.entity.Comment;
import com.share.linxiang.mapper.CommentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/comment")
@RequiredArgsConstructor
public class AdminCommentController {

    private final CommentMapper commentMapper;

    @GetMapping
    public Result<IPage<Comment>> getCommentList(@RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        Page<Comment> pageParam = new Page<>(page, size);
        return Result.success(commentMapper.selectPage(pageParam,
                new LambdaQueryWrapper<Comment>().orderByDesc(Comment::getCreateTime)));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        commentMapper.deleteById(id);
        return Result.success(null);
    }
}
