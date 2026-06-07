package com.example.evaluation.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("product_evaluation")
public class Evaluation {
    @TableId(type = IdType.AUTO)
    private Long evaluationId;
    private Long productId;
    private Long userId;
    /** 星级评分, 1-5 */
    private Integer starScore;
    private String content;
    /** 评价图片地址, 多个用逗号分隔 */
    private String imgUrls;
    private Integer likeCount;
    private Integer replyCount;
    private Integer reportCount;
    /** 0-待审核 1-审核通过 2-审核驳回 */
    private Integer status;
    /** 评价综合权重 */
    private BigDecimal weight;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer isDeleted;
}
