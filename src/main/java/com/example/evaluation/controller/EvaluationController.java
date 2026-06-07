package com.example.evaluation.controller;

import com.example.evaluation.common.Result;
import com.example.evaluation.dto.EvaluationSubmitDTO;
import com.example.evaluation.dto.EvaluationVO;
import com.example.evaluation.dto.ProductScoreVO;
import com.example.evaluation.service.EvaluationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/evaluations")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService evaluationService;

    @PostMapping
    public Result<?> submit(@Valid @RequestBody EvaluationSubmitDTO dto,
                            Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        evaluationService.submitEvaluation(userId, dto);
        return Result.ok("评价提交成功, 等待审核");
    }

    @GetMapping("/product/{productId}")
    public Result<List<EvaluationVO>> listByProduct(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(evaluationService.listByProduct(productId, page, size));
    }

    @GetMapping("/product/{productId}/score")
    public Result<ProductScoreVO> getScore(@PathVariable Long productId) {
        return Result.ok(evaluationService.getProductScore(productId));
    }

    @PutMapping("/{id}/audit")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public Result<?> audit(@PathVariable Long id, @RequestParam boolean approved) {
        evaluationService.auditEvaluation(id, approved);
        return Result.ok(approved ? "审核通过" : "审核驳回");
    }
}
