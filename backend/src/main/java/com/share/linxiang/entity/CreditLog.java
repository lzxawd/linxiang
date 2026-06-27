package com.share.linxiang.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("credit_log")
public class CreditLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("user_id")
    private Long userId;
    @TableField("change_score")
    private Integer changeScore;
    private String reason;
    @TableField("related_id")
    private Long relatedId;
    @TableField("create_time")
    private LocalDateTime createTime;
}
