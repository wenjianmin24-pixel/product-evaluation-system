package com.example.evaluation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.evaluation.dto.EvaluationSubmitDTO;
import com.example.evaluation.dto.EvaluationVO;
import com.example.evaluation.dto.ProductScoreVO;
import com.example.evaluation.entity.Evaluation;
import com.example.evaluation.entity.Product;
import com.example.evaluation.entity.User;
import com.example.evaluation.mapper.EvaluationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EvaluationService {

    private final EvaluationMapper evaluationMapper;
    private final UserService userService;
    private final ProductService productService;
    private final ScoreCalculateService scoreCalc;

    @Transactional
    public Evaluation submitEvaluation(Long userId, EvaluationSubmitDTO dto) {
        User user = userService.getById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        Evaluation eval = new Evaluation();
        eval.setProductId(dto.getProductId());
        eval.setUserId(userId);
        eval.setStarScore(dto.getStarScore());
        eval.setContent(dto.getContent());
        eval.setImgUrls(dto.getImgUrls());
        eval.setLikeCount(0);
        eval.setReplyCount(0);
        eval.setReportCount(0);
        eval.setStatus(0);  // 待审核
        evaluationMapper.insert(eval);
        return eval;
    }

    @Transactional
    public void auditEvaluation(Long evaluationId, boolean approved) {
        Evaluation eval = evaluationMapper.selectById(evaluationId);
        if (eval == null) {
            throw new IllegalArgumentException("评价不存在");
        }
        if (eval.getStatus() != 0) {
            throw new IllegalArgumentException("该评价已审核过");
        }

        if (approved) {
            eval.setStatus(1);  // 审核通过
            // 计算权重
            User user = userService.getById(eval.getUserId());
            double weight = scoreCalc.calcComprehensiveWeight(user, eval);
            eval.setWeight(BigDecimal.valueOf(weight));
            evaluationMapper.updateById(eval);
            // 重算商品综合评分
            productService.recalculateScore(eval.getProductId());
        } else {
            eval.setStatus(2);  // 审核驳回
            evaluationMapper.updateById(eval);
        }
    }

    public List<EvaluationVO> listByProduct(Long productId, int page, int size) {
        Page<Evaluation> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Evaluation> wrapper = new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getProductId, productId)
                .eq(Evaluation::getStatus, 1)
                .orderByDesc(Evaluation::getCreateTime);
        Page<Evaluation> result = evaluationMapper.selectPage(pageParam, wrapper);

        return result.getRecords().stream().map(e -> {
            EvaluationVO vo = new EvaluationVO();
            vo.setEvaluationId(e.getEvaluationId());
            vo.setProductId(e.getProductId());
            vo.setUserId(e.getUserId());
            User u = userService.getById(e.getUserId());
            vo.setUsername(u != null ? u.getUsername() : "未知用户");
            vo.setStarScore(e.getStarScore());
            vo.setContent(e.getContent());
            vo.setImgUrls(e.getImgUrls());
            vo.setLikeCount(e.getLikeCount());
            vo.setReplyCount(e.getReplyCount());
            vo.setStatus(e.getStatus());
            vo.setWeight(e.getWeight());
            vo.setCreateTime(e.getCreateTime() != null ? e.getCreateTime().toString() : "");
            return vo;
        }).collect(Collectors.toList());
    }

    public List<Evaluation> getApprovedByProduct(Long productId) {
        return evaluationMapper.selectList(new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getProductId, productId)
                .eq(Evaluation::getStatus, 1));
    }

    public ProductScoreVO getProductScore(Long productId) {
        Product product = productService.getById(productId);
        List<Evaluation> approved = getApprovedByProduct(productId);

        ProductScoreVO vo = new ProductScoreVO();
        vo.setProductId(productId);
        vo.setProductName(product != null ? product.getProductName() : "");
        vo.setComprehensiveScore(scoreCalc.calcProductScore(approved));
        vo.setEvaluationCount(approved.size());
        vo.setSimpleAverage(scoreCalc.calcSimpleAverage(approved));

        // 星级分布
        double[] dist = new double[5];
        for (Evaluation e : approved) {
            dist[e.getStarScore() - 1]++;
        }
        if (approved.size() > 0) {
            for (int i = 0; i < 5; i++) {
                dist[i] = Math.round(dist[i] / approved.size() * 1000.0) / 10.0;
            }
        }
        vo.setStarDistribution(dist);
        return vo;
    }
}
