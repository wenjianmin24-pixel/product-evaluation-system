package com.example.evaluation.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("evaluation_report")
public class EvaluationReport {
    @TableId(type = IdType.AUTO)
    private Long reportId;
    private Long evaluationId;
    private Long reportUserId;
    /** 0-恶意评价 1-虚假宣传 2-违规内容 3-其他 */
    private Integer reportType;
    private String reportReason;
    /** 0-待处理 1-已处理 2-驳回 */
    private Integer status;
    private String handleResult;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private LocalDateTime handleTime;
}
