package com.example.evaluation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.evaluation.entity.Evaluation;
import com.example.evaluation.entity.Product;
import com.example.evaluation.mapper.EvaluationMapper;
import com.example.evaluation.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductMapper productMapper;
    private final EvaluationMapper evaluationMapper;
    private final ScoreCalculateService scoreCalc;

    public Product getById(Long productId) {
        return productMapper.selectById(productId);
    }

    public Page<Product> listProducts(int page, int size) {
        return productMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getStatus, 1)
                        .orderByDesc(Product::getCreateTime)
        );
    }

    @Transactional
    public void recalculateScore(Long productId) {
        List<Evaluation> approved = evaluationMapper.selectList(
                new LambdaQueryWrapper<Evaluation>()
                        .eq(Evaluation::getProductId, productId)
                        .eq(Evaluation::getStatus, 1)
        );
        BigDecimal score = scoreCalc.calcProductScore(approved);
        Product product = productMapper.selectById(productId);
        if (product != null) {
            product.setComprehensiveScore(score);
            productMapper.updateById(product);
        }
    }
}
