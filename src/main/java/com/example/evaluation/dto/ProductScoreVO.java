package com.example.evaluation.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductScoreVO {
    private Long productId;
    private String productName;
    private BigDecimal comprehensiveScore;
    private long evaluationCount;
    /** 各星级占比, index 0=1星, 4=5星 */
    private double[] starDistribution;
    /** 加权平均分 vs 简单平均分 对比 */
    private BigDecimal simpleAverage;
}
