package com.share.linxiang.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("borrow_order")
public class BorrowOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("item_id")
    private Long itemId;
    @TableField("borrower_id")
    private Long borrowerId;
    @TableField("owner_id")
    private Long ownerId;
    @TableField("start_time")
    private LocalDateTime startTime;
    @TableField("end_time")
    private LocalDateTime endTime;
    @TableField("expected_return_time")
    private LocalDateTime expectedReturnTime;
    private Integer status;
}
