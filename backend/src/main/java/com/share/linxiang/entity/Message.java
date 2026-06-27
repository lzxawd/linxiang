package com.share.linxiang.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("message")
public class Message {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("user_id")
    private Long userId;
    @TableField("sender_id")
    private Long senderId;
    private String title;
    private String content;
    private Integer type;
    @TableField("is_read")
    private Integer isRead;
    @TableField("related_id")
    private Long relatedId;
    @TableField("create_time")
    private LocalDateTime createTime;
}
