package com.share.linxiang.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.share.linxiang.entity.BorrowOrder;

public interface BorrowOrderService {
    void apply(Long itemId, Long borrowerId);
    void cancel(Long orderId, Long userId);
    void agree(Long orderId, Long ownerId);
    void reject(Long orderId, Long ownerId);
    void confirmReturn(Long orderId, Long borrowerId);
    IPage<BorrowOrder> getMyOrders(Long userId, int page, int size);
    IPage<BorrowOrder> getMyPublishOrders(Long userId, int page, int size);
}
