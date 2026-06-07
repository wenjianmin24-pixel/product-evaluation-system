package com.example.evaluation.service;

import com.example.evaluation.entity.Evaluation;
import com.example.evaluation.entity.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 多维度加权综合评分计算引擎
 *
 * W1 = 0.5 + (creditScore / 100.0) * 0.7  → [0.5, 1.2]
 * W2 = exp(-0.003 * t)                    → t = 距今天数
 * W3 = 0.8 + contentBonus + mediaBonus + interactionBonus → [0.8, 1.5]
 * W  = W1 * W2 * W3
 * Score = Σ(starScore_i * weight_i) / Σ(weight_i)
 */
@Slf4j
@Service
public class ScoreCalculateService {

    private static final double DECAY_LAMBDA = 0.003;

    /**
     * 计算用户信誉权重 W1
     * W1 = 0.5 + (creditScore / 100.0) * 0.7
     * 范围: [0.5, 1.2]
     */
    public double calcUserCreditWeight(int creditScore) {
        if (creditScore < 0) creditScore = 0;
        if (creditScore > 100) creditScore = 100;
        double w1 = 0.5 + (creditScore / 100.0) * 0.7;
        return round4(w1);
    }

    /**
     * 计算时间衰减权重 W2
     * W2 = exp(-lambda * daysSincePublish)
     * 使用指数衰减模型: 评价时间越近, 权重越高
     */
    public double calcTimeDecayWeight(long daysSincePublish) {
        if (daysSincePublish < 0) daysSincePublish = 0;
        double w2 = Math.exp(-DECAY_LAMBDA * daysSincePublish);
        return round6(w2);
    }

    /**
     * 基于 evaluation.createTime 和当前时间计算时间衰减权重
     */
    public double calcTimeDecayWeight(LocalDateTime createTime) {
        long days = ChronoUnit.DAYS.between(createTime, LocalDateTime.now());
        return calcTimeDecayWeight(days);
    }

    /**
     * 计算评价质量权重 W3
     * 基础分 0.8, 根据内容长度、多媒体、互动数据累加
     * 范围: [0.8, 1.5]
     *
     * @param content  评价文字内容
     * @param hasImage 是否包含图片
     * @param hasVideo 是否包含视频
     * @param likes    点赞数
     * @param replies  回复数
     */
    public double calcContentQualityWeight(String content, boolean hasImage,
                                           boolean hasVideo, int likes, int replies) {
        double w3 = 0.8;

        // 内容长度加分
        if (content != null) {
            int len = content.length();
            if (len >= 300) {
                w3 += 0.4;
            } else if (len >= 100) {
                w3 += 0.2;
            }
        }

        // 多媒体附件加分 (可叠加)
        if (hasImage) w3 += 0.2;
        if (hasVideo) w3 += 0.3;

        // 互动数据加分
        if (likes >= 50) {
            w3 += 0.2;
        } else if (likes >= 10) {
            w3 += 0.1;
        }

        if (replies >= 5) {
            w3 += 0.1;
        }

        if (w3 > 1.5) w3 = 1.5;
        return round4(w3);
    }

    /**
     * 计算评价的综合权重 W
     * W = W1 * W2 * W3
     */
    public double calcComprehensiveWeight(User user, Evaluation evaluation) {
        double w1 = calcUserCreditWeight(user.getCreditScore());
        double w2 = calcTimeDecayWeight(evaluation.getCreateTime());
        double w3 = calcContentQualityWeight(
                evaluation.getContent(),
                evaluation.getImgUrls() != null && !evaluation.getImgUrls().isEmpty(),
                false,  // video not separately tracked in demo
                evaluation.getLikeCount(),
                evaluation.getReplyCount()
        );
        double w = w1 * w2 * w3;
        log.debug("W1={}, W2={}, W3={}, W={}", w1, w2, w3, w);
        return round4(w);
    }

    /**
     * 计算商品的综合评分
     * Score = Σ(starScore_i * weight_i) / Σ(weight_i)
     *
     * @param approvedEvals 状态为"审核通过"的评价列表
     * @return 综合评分, 保留2位小数; 无有效评价时返回0
     */
    public BigDecimal calcProductScore(List<Evaluation> approvedEvals) {
        if (approvedEvals == null || approvedEvals.isEmpty()) {
            return BigDecimal.ZERO;
        }

        double totalWeightedScore = 0.0;
        double totalWeight = 0.0;

        for (Evaluation eval : approvedEvals) {
            double weight = eval.getWeight() != null ? eval.getWeight().doubleValue() : 1.0;
            totalWeightedScore += eval.getStarScore() * weight;
            totalWeight += weight;
        }

        if (totalWeight == 0.0) {
            return BigDecimal.ZERO;
        }

        double score = totalWeightedScore / totalWeight;
        return BigDecimal.valueOf(score).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 计算简单算术平均分 (用于对比)
     */
    public BigDecimal calcSimpleAverage(List<Evaluation> evals) {
        if (evals == null || evals.isEmpty()) {
            return BigDecimal.ZERO;
        }
        double sum = evals.stream().mapToInt(Evaluation::getStarScore).sum();
        return BigDecimal.valueOf(sum / evals.size()).setScale(2, RoundingMode.HALF_UP);
    }

    private double round4(double value) {
        return BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP).doubleValue();
    }

    private double round6(double value) {
        return BigDecimal.valueOf(value).setScale(6, RoundingMode.HALF_UP).doubleValue();
    }
}
