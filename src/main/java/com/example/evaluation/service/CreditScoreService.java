package com.example.evaluation.service;

import com.example.evaluation.entity.User;
import com.example.evaluation.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户信誉分管理
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreditScoreService {

    private final UserMapper userMapper;

    /** 发布评价经审核通过 +2 (每日上限10) */
    public void addForApprovedEval(Long userId) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            int newScore = Math.min(user.getCreditScore() + 2, 100);
            user.setCreditScore(newScore);
            userMapper.updateById(user);
            log.info("用户信誉分变更: userId={}, +2, newScore={}", userId, newScore);
        }
    }

    /** 评价被举报经核实为违规 -10 */
    public void deductForViolation(Long userId) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            int newScore = Math.max(user.getCreditScore() - 10, 0);
            user.setCreditScore(newScore);
            userMapper.updateById(user);
            log.info("用户信誉分变更: userId={}, -10 (违规), newScore={}", userId, newScore);
        }
    }

    /** 发布恶意评价 -20 */
    @Transactional
    public void deductForMalicious(Long userId) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            int newScore = Math.max(user.getCreditScore() - 20, 0);
            user.setCreditScore(newScore);
            userMapper.updateById(user);
            log.info("用户信誉分变更: userId={}, -20 (恶意评价), newScore={}", userId, newScore);
        }
    }
}
