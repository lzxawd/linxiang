package com.share.linxiang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.share.linxiang.common.BusinessException;
import com.share.linxiang.entity.BorrowOrder;
import com.share.linxiang.entity.CreditLog;
import com.share.linxiang.entity.Item;
import com.share.linxiang.entity.Message;
import com.share.linxiang.entity.User;
import com.share.linxiang.mapper.BorrowOrderMapper;
import com.share.linxiang.mapper.CreditLogMapper;
import com.share.linxiang.mapper.ItemMapper;
import com.share.linxiang.mapper.MessageMapper;
import com.share.linxiang.mapper.UserMapper;
import com.share.linxiang.service.BorrowOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BorrowOrderServiceImpl implements BorrowOrderService {

    private final BorrowOrderMapper borrowOrderMapper;
    private final ItemMapper itemMapper;
    private final UserMapper userMapper;
    private final MessageMapper messageMapper;
    private final CreditLogMapper creditLogMapper;

    @Override
    public void apply(Long itemId, Long borrowerId) {
        Item item = itemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException("物品不存在");
        }
        if (item.getStatus() == null || item.getStatus() != 1) {
            throw new BusinessException("该物品当前不可借用");
        }
        if (item.getOwnerId().equals(borrowerId)) {
            throw new BusinessException("不能借用自己发布的物品");
        }

        User borrower = userMapper.selectById(borrowerId);

        BorrowOrder order = new BorrowOrder();
        order.setItemId(itemId);
        order.setBorrowerId(borrowerId);
        order.setOwnerId(item.getOwnerId());
        order.setStartTime(LocalDateTime.now());
        order.setStatus(0);
        borrowOrderMapper.insert(order);

        Message message = new Message();
        message.setUserId(item.getOwnerId());
        message.setType(0);
        message.setTitle("借用申请");
        message.setContent((borrower != null ? borrower.getNickname() : "用户") + " 想借用您的「" + item.getTitle() + "」");
        message.setRelatedId(order.getId());
        message.setIsRead(0);
        message.setCreateTime(LocalDateTime.now());
        messageMapper.insert(message);
    }

    @Override
    public void cancel(Long orderId, Long userId) {
        BorrowOrder order = borrowOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getBorrowerId().equals(userId)) {
            throw new BusinessException("无权取消该订单");
        }
        if (order.getStatus() != 0 && order.getStatus() != 1) {
            throw new BusinessException("当前订单状态不允许取消");
        }

        Integer oldStatus = order.getStatus();
        order.setStatus(4);
        borrowOrderMapper.updateById(order);

        // 如果已同意，恢复物品状态为可借用
        if (oldStatus.equals(1)) {
            Item item = itemMapper.selectById(order.getItemId());
            if (item != null) {
                item.setStatus(1);
                itemMapper.updateById(item);
            }
        }

        Item item = itemMapper.selectById(order.getItemId());
        Message message = new Message();
        message.setUserId(order.getOwnerId());
        message.setType(1);
        message.setTitle("借用申请已取消");
        message.setContent("借用人已取消了「" + (item != null ? item.getTitle() : "物品") + "」的借用申请");
        message.setRelatedId(orderId);
        message.setIsRead(0);
        message.setCreateTime(LocalDateTime.now());
        messageMapper.insert(message);
    }

    @Override
    public void agree(Long orderId, Long ownerId) {
        BorrowOrder order = borrowOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getOwnerId().equals(ownerId)) {
            throw new BusinessException("无权操作该订单");
        }

        order.setStatus(1);
        order.setExpectedReturnTime(LocalDateTime.now().plusDays(7));
        borrowOrderMapper.updateById(order);

        Item item = itemMapper.selectById(order.getItemId());
        if (item != null) {
            item.setStatus(2);
            itemMapper.updateById(item);
        }

        Message message = new Message();
        message.setUserId(order.getBorrowerId());
        message.setType(1);
        message.setTitle("借用申请已通过");
        message.setContent("您申请借用的物品已通过，请联系物主取物");
        message.setRelatedId(orderId);
        message.setIsRead(0);
        message.setCreateTime(LocalDateTime.now());
        messageMapper.insert(message);
    }

    @Override
    public void reject(Long orderId, Long ownerId) {
        BorrowOrder order = borrowOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getOwnerId().equals(ownerId)) {
            throw new BusinessException("无权操作该订单");
        }

        order.setStatus(4);
        borrowOrderMapper.updateById(order);

        Item item = itemMapper.selectById(order.getItemId());

        Message message = new Message();
        message.setUserId(order.getBorrowerId());
        message.setType(1);
        message.setTitle("借用申请被拒绝");
        message.setContent("您申请借用的「" + (item != null ? item.getTitle() : "物品") + "」已被拒绝");
        message.setRelatedId(orderId);
        message.setIsRead(0);
        message.setCreateTime(LocalDateTime.now());
        messageMapper.insert(message);
    }

    @Override
    public void confirmReturn(Long orderId, Long borrowerId) {
        BorrowOrder order = borrowOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getBorrowerId().equals(borrowerId)) {
            throw new BusinessException("无权操作该订单");
        }

        LocalDateTime now = LocalDateTime.now();
        order.setStatus(3);
        order.setEndTime(now);
        borrowOrderMapper.updateById(order);

        Item item = itemMapper.selectById(order.getItemId());
        if (item != null) {
            item.setStatus(1);
            itemMapper.updateById(item);
        }

        // 判断超期
        boolean overdue = order.getExpectedReturnTime() != null
                && now.isAfter(order.getExpectedReturnTime());
        int scoreChange = overdue ? -10 : 5;
        String reason = overdue ? "超期归还物品" : "按时归还物品";

        CreditLog creditLog = new CreditLog();
        creditLog.setUserId(order.getBorrowerId());
        creditLog.setChangeScore(scoreChange);
        creditLog.setReason(reason);
        creditLog.setRelatedId(orderId);
        creditLog.setCreateTime(now);
        creditLogMapper.insert(creditLog);

        User borrower = userMapper.selectById(order.getBorrowerId());
        if (borrower != null) {
            borrower.setCreditScore(borrower.getCreditScore() + scoreChange);
            userMapper.updateById(borrower);
        }

        Message message = new Message();
        message.setUserId(order.getOwnerId());
        message.setType(2);
        message.setTitle("归还确认");
        message.setContent("借用人已确认归还您的物品");
        message.setRelatedId(orderId);
        message.setIsRead(0);
        message.setCreateTime(now);
        messageMapper.insert(message);
    }

    @Override
    public IPage<BorrowOrder> getMyOrders(Long userId, int page, int size) {
        LambdaQueryWrapper<BorrowOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BorrowOrder::getBorrowerId, userId)
               .orderByDesc(BorrowOrder::getId);
        Page<BorrowOrder> p = new Page<>(page, size);
        return borrowOrderMapper.selectPage(p, wrapper);
    }

    @Override
    public IPage<BorrowOrder> getMyPublishOrders(Long userId, int page, int size) {
        LambdaQueryWrapper<BorrowOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BorrowOrder::getOwnerId, userId)
               .orderByDesc(BorrowOrder::getId);
        Page<BorrowOrder> p = new Page<>(page, size);
        return borrowOrderMapper.selectPage(p, wrapper);
    }
}
