package com.share.linxiang.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("comment")
public class Comment {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("order_id")
    private Long orderId;
    @TableField("user_id")
    private Long userId;
    private Integer score;
    private String content;
    @TableField("create_time")
    private LocalDateTime createTime;
}
