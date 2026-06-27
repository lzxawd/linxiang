package com.share.linxiang.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.share.linxiang.entity.Message;

public interface MessageService {
    IPage<Message> getMessages(Long userId, int page, int size);
    void markAsRead(Long messageId, Long userId);
    void markAllAsRead(Long userId);
    void sendMessage(Long userId, String title, String content, Integer type, Long relatedId);
}
