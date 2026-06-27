package com.share.linxiang.service;

import com.share.linxiang.entity.Message;

import java.util.List;
import java.util.Map;

public interface ChatService {
    void sendMessage(Long userId, Long orderId, String content);
    List<Map<String, Object>> getMessages(Long userId, Long orderId);
    List<Map<String, Object>> getConversations(Long userId);
    Map<String, Object> getUnreadCount(Long userId);
}
