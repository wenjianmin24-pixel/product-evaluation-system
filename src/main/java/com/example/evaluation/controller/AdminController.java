package com.example.evaluation.controller;

import com.example.evaluation.common.Result;
import com.example.evaluation.service.CreditScoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final CreditScoreService creditScoreService;

    @PutMapping("/users/{userId}/credit/deduct")
    @PreAuthorize("hasRole('ADMINISTRATOR')")
    public Result<?> deductCredit(@PathVariable Long userId, @RequestParam String reason) {
        switch (reason) {
            case "violation" -> creditScoreService.deductForViolation(userId);
            case "malicious" -> creditScoreService.deductForMalicious(userId);
            default -> throw new IllegalArgumentException("未知的扣分原因: " + reason);
        }
        return Result.ok("信誉分扣减成功");
    }
}
