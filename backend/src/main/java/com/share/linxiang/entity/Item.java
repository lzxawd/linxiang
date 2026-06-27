package com.share.linxiang.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("item")
public class Item {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    @TableField("category_id")
    private Long categoryId;
    private String description;
    @TableField("image_url")
    private String imageUrl;
    private BigDecimal deposit;
    @TableField("owner_id")
    private Long ownerId;
    private Integer status;
    @TableField("create_time")
    private LocalDateTime createTime;
}
