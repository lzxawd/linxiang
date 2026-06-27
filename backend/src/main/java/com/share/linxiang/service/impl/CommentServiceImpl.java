package com.share.linxiang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.share.linxiang.common.BusinessException;
import com.share.linxiang.entity.BorrowOrder;
import com.share.linxiang.entity.Comment;
import com.share.linxiang.entity.CreditLog;
import com.share.linxiang.entity.User;
import com.share.linxiang.mapper.BorrowOrderMapper;
import com.share.linxiang.mapper.CommentMapper;
import com.share.linxiang.mapper.CreditLogMapper;
import com.share.linxiang.mapper.UserMapper;
import com.share.linxiang.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private BorrowOrderMapper borrowOrderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CreditLogMapper creditLogMapper;

    @Override
    @Transactional
    public void addComment(Long userId, Long orderId, Integer score, String content) {
        // 1. 检查同一订单同一用户是否已评价
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getOrderId, orderId)
               .eq(Comment::getUserId, userId);
        if (commentMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("您已经评价过该订单");
        }

        // 2. 插入评价
        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setOrderId(orderId);
        comment.setScore(score);
        comment.setContent(content);
        comment.setCreateTime(LocalDateTime.now());
        commentMapper.insert(comment);

        // 3. 给物主加信用分（好评 +2）
        BorrowOrder order = borrowOrderMapper.selectById(orderId);
        if (order != null && score >= 4) {
            Long ownerId = order.getOwnerId();
            // 记录积分日志
            CreditLog log = new CreditLog();
            log.setUserId(ownerId);
            log.setChangeScore(2);
            log.setReason("获得好评");
            log.setRelatedId(orderId);
            log.setCreateTime(LocalDateTime.now());
            creditLogMapper.insert(log);

            // 更新物主积分
            User owner = userMapper.selectById(ownerId);
            if (owner != null) {
                owner.setCreditScore(owner.getCreditScore() + 2);
                userMapper.updateById(owner);
            }
        }
    }

    @Override
    public List<Comment> getItemComments(Long itemId) {
        LambdaQueryWrapper<BorrowOrder> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.eq(BorrowOrder::getItemId, itemId);
        List<BorrowOrder> orders = borrowOrderMapper.selectList(orderWrapper);
        if (orders.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> orderIds = orders.stream()
                .map(BorrowOrder::getId)
                .collect(Collectors.toList());
        LambdaQueryWrapper<Comment> commentWrapper = new LambdaQueryWrapper<>();
        commentWrapper.in(Comment::getOrderId, orderIds)
                      .orderByDesc(Comment::getCreateTime);
        return commentMapper.selectList(commentWrapper);
    }
}
