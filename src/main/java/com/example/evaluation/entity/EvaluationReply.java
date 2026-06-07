package com.example.evaluation.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("evaluation_reply")
public class EvaluationReply {
    @TableId(type = IdType.AUTO)
    private Long replyId;
    private Long evaluationId;
    private Long userId;
    private String content;
    /** 是否商家官方回复: 0-否 1-是 */
    private Integer isMerchantReply;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableLogic
    private Integer isDeleted;
}
