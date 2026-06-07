package com.example.evaluation.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long productId;
    private Long merchantId;
    private String productName;
    private Long categoryId;
    private BigDecimal price;
    private String description;
    private String coverImg;
    /** 0-待审核 1-已上架 2-已下架 3-审核驳回 */
    private Integer status;
    /** 商品综合评分, 默认0, 范围1-5 */
    private BigDecimal comprehensiveScore;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer isDeleted;
}
