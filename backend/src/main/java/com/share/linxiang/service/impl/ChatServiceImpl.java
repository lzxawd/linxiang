package com.share.linxiang.service.impl;

import com.share.linxiang.common.BusinessException;
import com.share.linxiang.entity.BorrowOrder;
import com.share.linxiang.entity.Item;
import com.share.linxiang.entity.Message;
import com.share.linxiang.entity.User;
import com.share.linxiang.mapper.BorrowOrderMapper;
import com.share.linxiang.mapper.ItemMapper;
import com.share.linxiang.mapper.MessageMapper;
import com.share.linxiang.mapper.UserMapper;
import com.share.linxiang.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final MessageMapper messageMapper;
    private final BorrowOrderMapper borrowOrderMapper;
    private final ItemMapper itemMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public void sendMessage(Long userId, Long orderId, String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new BusinessException("消息内容不能为空");
        }

        BorrowOrder order = borrowOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 校验当前用户是订单参与方
        boolean isParticipant = order.getBorrowerId().equals(userId) || order.getOwnerId().equals(userId);
        if (!isParticipant) {
            throw new BusinessException("不是该订单的参与方");
        }

        // 已取消的订单不能发消息
        if (order.getStatus() == 4) {
            throw new BusinessException("订单已取消，无法发送消息");
        }

        // 确定接收者
        Long receiverId = order.getBorrowerId().equals(userId) ? order.getOwnerId() : order.getBorrowerId();

        // 获取物品名称
        Item item = itemMapper.selectById(order.getItemId());
        String itemTitle = item != null ? item.getTitle() : "物品";

        // 创建消息
        Message message = new Message();
        message.setUserId(receiverId);
        message.setSenderId(userId);
        message.setTitle("关于「" + itemTitle + "」的沟通");
        message.setContent(content.trim());
        message.setType(4);
        message.setIsRead(0);
        message.setRelatedId(orderId);
        message.setCreateTime(LocalDateTime.now());
        messageMapper.insert(message);
    }

    @Override
    @Transactional
    public List<Map<String, Object>> getMessages(Long userId, Long orderId) {
        BorrowOrder order = borrowOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        boolean isParticipant = order.getBorrowerId().equals(userId) || order.getOwnerId().equals(userId);
        if (!isParticipant) {
            throw new BusinessException("无权查看该订单消息");
        }

        // 自动标为已读
        messageMapper.markChatAsRead(orderId, userId);

        // 查询聊天记录
        List<Message> messages = messageMapper.selectChatMessages(orderId);

        // 组装返回数据
        List<Map<String, Object>> result = new ArrayList<>();
        for (Message msg : messages) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", msg.getId());
            item.put("senderId", msg.getSenderId());

            User sender = userMapper.selectById(msg.getSenderId());
            item.put("senderNickname", sender != null ? sender.getNickname() : "未知用户");
            item.put("senderAvatar", sender != null ? sender.getAvatar() : null);

            item.put("content", msg.getContent());
            item.put("isRead", msg.getIsRead());
            item.put("createTime", msg.getCreateTime());
            result.add(item);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getConversations(Long userId) {
        List<Long> orderIds = messageMapper.selectChatOrderIds(userId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Long orderId : orderIds) {
            BorrowOrder order = borrowOrderMapper.selectById(orderId);
            if (order == null) continue;

            // 确定对方
            Long otherId = order.getBorrowerId().equals(userId) ? order.getOwnerId() : order.getBorrowerId();
            User other = userMapper.selectById(otherId);

            // 物品信息
            Item item = itemMapper.selectById(order.getItemId());
            String itemTitle = item != null ? item.getTitle() : "未知物品";

            // 最新消息
            Message latest = messageMapper.selectLatestChatMessage(orderId);

            // 未读数
            Integer unread = messageMapper.countUnreadChat(orderId, userId);

            Map<String, Object> conv = new HashMap<>();
            conv.put("orderId", orderId);
            conv.put("itemTitle", itemTitle);
            conv.put("otherId", otherId);
            conv.put("otherNickname", other != null ? other.getNickname() : "未知用户");
            conv.put("otherAvatar", other != null ? other.getAvatar() : null);
            conv.put("lastMessage", latest != null ? latest.getContent() : "");
            conv.put("lastTime", latest != null ? latest.getCreateTime() : null);
            conv.put("unreadCount", unread != null ? unread : 0);
            result.add(conv);
        }

        // 按最新消息时间倒序
        result.sort((a, b) -> {
            LocalDateTime ta = (LocalDateTime) a.get("lastTime");
            LocalDateTime tb = (LocalDateTime) b.get("lastTime");
            if (ta == null && tb == null) return 0;
            if (ta == null) return 1;
            if (tb == null) return -1;
            return tb.compareTo(ta);
        });

        return result;
    }

    @Override
    public Map<String, Object> getUnreadCount(Long userId) {
        Integer count = messageMapper.countTotalUnreadChat(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("unreadCount", count != null ? count : 0);
        return result;
    }
}
