package com.share.linxiang.service;

import com.share.linxiang.entity.Comment;
import java.util.List;

public interface CommentService {
    void addComment(Long userId, Long orderId, Integer score, String content);
    List<Comment> getItemComments(Long itemId);
}
