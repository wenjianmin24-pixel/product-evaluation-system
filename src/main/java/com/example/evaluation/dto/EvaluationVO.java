package com.example.evaluation.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class EvaluationVO {
    private Long evaluationId;
    private Long productId;
    private Long userId;
    private String username;
    private Integer starScore;
    private String content;
    private String imgUrls;
    private Integer likeCount;
    private Integer replyCount;
    private Integer status;
    private BigDecimal weight;
    private String createTime;
}
