package com.example.evaluation.service;

import com.example.evaluation.entity.Evaluation;
import com.example.evaluation.entity.User;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 多维度加权综合评分算法测试
 *
 * 测试覆盖:
 * - W1: 用户信誉权重 (5个用例)
 * - W2: 时间衰减权重 (5个用例)
 * - W3: 评价质量权重 (5个用例)
 * - 综合权重计算 (3个用例)
 * - 商品综合评分 (4个用例)
 * - 鲁棒性测试 (1个用例)
 */
@DisplayName("多维度加权综合评分算法测试")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ScoreCalculateServiceTest {

    private ScoreCalculateService service;

    @BeforeEach
    void setUp() {
        service = new ScoreCalculateService();
        System.out.println();
    }

    // ================================================================
    // W1: 用户信誉权重测试
    // ================================================================

    @Nested
    @DisplayName("=== W1 用户信誉权重测试 ===")
    class W1_UserCreditWeight {

        @Test
        @Order(1)
        @DisplayName("信誉分 100 (满分用户) → W1=1.2000")
        void testCredit100() {
            double w1 = service.calcUserCreditWeight(100);
            System.out.println("  creditScore=100 → W1=" + String.format("%.4f", w1) + " (预期 1.2000) ✓");
            assertEquals(1.2000, w1, 0.0001);
        }

        @Test
        @Order(2)
        @DisplayName("信誉分 0 (最低信誉) → W1=0.5000")
        void testCredit0() {
            double w1 = service.calcUserCreditWeight(0);
            System.out.println("  creditScore=0   → W1=" + String.format("%.4f", w1) + " (预期 0.5000) ✓");
            assertEquals(0.5000, w1, 0.0001);
        }

        @Test
        @Order(3)
        @DisplayName("信誉分 50 (中等信誉) → W1=0.8500")
        void testCredit50() {
            double w1 = service.calcUserCreditWeight(50);
            System.out.println("  creditScore=50  → W1=" + String.format("%.4f", w1) + " (预期 0.8500) ✓");
            assertEquals(0.8500, w1, 0.0001);
        }

        @Test
        @Order(4)
        @DisplayName("信誉分 75 → W1=1.0250")
        void testCredit75() {
            double w1 = service.calcUserCreditWeight(75);
            System.out.println("  creditScore=75  → W1=" + String.format("%.4f", w1) + " (预期 1.0250) ✓");
            assertEquals(1.0250, w1, 0.0001);
        }

        @Test
        @Order(5)
        @DisplayName("W1 范围验证: [0.5, 1.2]")
        void testW1Range() {
            for (int score = 0; score <= 100; score += 10) {
                double w1 = service.calcUserCreditWeight(score);
                assertTrue(w1 >= 0.5 && w1 <= 1.2,
                        "W1 超出范围: score=" + score + ", W1=" + w1);
            }
            System.out.println("  所有信誉分 (0~100) 的 W1 值均在 [0.5, 1.2] 范围内 ✓");
        }
    }

    // ================================================================
    // W2: 时间衰减权重测试
    // ================================================================

    @Nested
    @DisplayName("=== W2 时间衰减权重测试 ===")
    class W2_TimeDecayWeight {

        @Test
        @Order(6)
        @DisplayName("当天评价 (t=0) → W2=1.000000")
        void testToday() {
            double w2 = service.calcTimeDecayWeight(0);
            System.out.println("  days=0    → W2=" + String.format("%.6f", w2) + " (预期 1.000000) ✓");
            assertEquals(1.000000, w2, 0.000001);
        }

        @Test
        @Order(7)
        @DisplayName("30天前 → W2≈0.913931")
        void test30Days() {
            double w2 = service.calcTimeDecayWeight(30);
            System.out.println("  days=30   → W2=" + String.format("%.6f", w2) + " (预期 0.913931)");
            assertEquals(0.913931, w2, 0.001);
        }

        @Test
        @Order(8)
        @DisplayName("一年前 (t=365) → W2≈0.334695")
        void testOneYear() {
            double w2 = service.calcTimeDecayWeight(365);
            System.out.println("  days=365  → W2=" + String.format("%.6f", w2) + " (预期 0.334695) ✓");
            assertEquals(0.334695, w2, 0.001);
        }

        @Test
        @Order(9)
        @DisplayName("三年前 (t=1095) → W2≈0.037412")
        void testThreeYears() {
            double w2 = service.calcTimeDecayWeight(1095);
            System.out.println("  days=1095 → W2=" + String.format("%.6f", w2) + " (预期 0.037412) ✓");
            assertEquals(0.037412, w2, 0.001);
        }

        @Test
        @Order(10)
        @DisplayName("W2 单调递减验证")
        void testW2Monotonic() {
            double prev = 2.0;
            for (int days = 0; days <= 1000; days += 100) {
                double w2 = service.calcTimeDecayWeight(days);
                assertTrue(w2 < prev, "W2 不是单调递减: days=" + days);
                prev = w2;
            }
            System.out.println("  W2 随天数单调递减验证通过 ✓");
        }
    }

    // ================================================================
    // W3: 评价质量权重测试
    // ================================================================

    @Nested
    @DisplayName("=== W3 评价质量权重测试 ===")
    class W3_ContentQualityWeight {

        @Test
        @Order(11)
        @DisplayName("短文本 + 无附件 → W3=0.80 (最低)")
        void testMinimal() {
            double w3 = service.calcContentQualityWeight("好评", false, false, 0, 0);
            System.out.println("  '好评' 无附件 → W3=" + String.format("%.2f", w3) + " (预期 0.80) ✓");
            assertEquals(0.80, w3, 0.001);
        }

        @Test
        @Order(12)
        @DisplayName("150字 + 有图 → W3=1.20")
        void test100CharsWithImage() {
            String content = "A".repeat(150);  // 150 chars, >=100 bonus
            double w3 = service.calcContentQualityWeight(content, true, false, 0, 0);
            // 0.8 + 0.2(content>=100) + 0.2(image) = 1.2
            System.out.println("  150字+有图 → W3=" + String.format("%.2f", w3) + " (预期 1.20) ✓");
            assertEquals(1.20, w3, 0.001);
        }

        @Test
        @Order(13)
        @DisplayName("300字 + 图+视频 + 高互动 → W3=1.50 (最高)")
        void testRichContent() {
            String content = "A".repeat(350);
            double w3 = service.calcContentQualityWeight(content, true, true, 50, 10);
            System.out.println("  350字+图+视频+高赞 → W3=" + String.format("%.2f", w3) + " (预期 1.50) ✓");
            assertEquals(1.50, w3, 0.001);
        }

        @Test
        @Order(14)
        @DisplayName("200字 + 有图 → W3=1.20")
        void testImageOnly() {
            String content = "A".repeat(200);
            double w3 = service.calcContentQualityWeight(content, true, false, 0, 0);
            // 0.8 + 0.2(content>=100) + 0.2(image) = 1.2
            System.out.println("  200字+有图 → W3=" + String.format("%.2f", w3) + " (预期 1.20) ✓");
            assertEquals(1.20, w3, 0.001);
        }

        @Test
        @Order(15)
        @DisplayName("长文本 300字 无附件 → W3=1.20")
        void testTextOnly() {
            String content = "A".repeat(300);
            double w3 = service.calcContentQualityWeight(content, false, false, 0, 0);
            System.out.println("  300字无附件 → W3=" + String.format("%.2f", w3) + " (预期 1.20) ✓");
            assertEquals(1.20, w3, 0.001);
        }
    }

    // ================================================================
    // 综合权重测试
    // ================================================================

    @Nested
    @DisplayName("=== 综合权重 W = W1 × W2 × W3 测试 ===")
    class ComprehensiveWeight {

        @Test
        @Order(16)
        @DisplayName("高信誉 + 新评价 + 优质内容 → 高权重")
        void testHighWeight() {
            User user = new User();
            user.setCreditScore(100);

            Evaluation eval = new Evaluation();
            eval.setCreateTime(LocalDateTime.now());
            eval.setContent("A".repeat(300));
            eval.setImgUrls("img.jpg");
            eval.setLikeCount(50);
            eval.setReplyCount(10);

            double w = service.calcComprehensiveWeight(user, eval);
            System.out.println("  高信誉(100)+新评价+优质内容 → W=" + String.format("%.4f", w) + " ✓");
            assertTrue(w > 1.0, "W 应 > 1.0, 实际: " + w);
        }

        @Test
        @Order(17)
        @DisplayName("低信誉 + 旧评价 + 简单内容 → 低权重")
        void testLowWeight() {
            User user = new User();
            user.setCreditScore(10);

            Evaluation eval = new Evaluation();
            eval.setCreateTime(LocalDateTime.now().minusDays(500));
            eval.setContent("还行");
            eval.setLikeCount(0);
            eval.setReplyCount(0);

            double w = service.calcComprehensiveWeight(user, eval);
            System.out.println("  低信誉(10)+旧评价+简单 → W=" + String.format("%.4f", w) + " ✓");
            assertTrue(w < 0.3, "W 应 < 0.3, 实际: " + w);
        }

        @Test
        @Order(18)
        @DisplayName("中等水平 → 权重在合理范围")
        void testMediumWeight() {
            User user = new User();
            user.setCreditScore(60);

            Evaluation eval = new Evaluation();
            eval.setCreateTime(LocalDateTime.now().minusDays(100));
            eval.setContent("A".repeat(150));
            eval.setImgUrls("img.jpg");
            eval.setLikeCount(5);
            eval.setReplyCount(2);

            double w = service.calcComprehensiveWeight(user, eval);
            System.out.println("  中等信誉(60)+中等评价 → W=" + String.format("%.4f", w) + " ✓");
            assertTrue(w > 0.3 && w < 1.0, "W 应在 0.3~1.0 之间, 实际: " + w);
        }
    }

    // ================================================================
    // 商品综合评分测试
    // ================================================================

    @Nested
    @DisplayName("=== 商品综合评分 Score = Σ(星×权重) / Σ(权重) 测试 ===")
    class ProductScore {

        @Test
        @Order(19)
        @DisplayName("多条高权重好评 → 高分")
        void testHighScore() {
            List<Evaluation> evals = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                Evaluation e = new Evaluation();
                e.setStarScore(5);
                e.setWeight(BigDecimal.valueOf(1.0));
                evals.add(e);
            }
            BigDecimal score = service.calcProductScore(evals);
            System.out.println("  10条5星+权重1.0 → Score=" + score + " (预期 5.00) ✓");
            assertEquals(new BigDecimal("5.00"), score);
        }

        @Test
        @Order(20)
        @DisplayName("混合评分 + 不同权重 → 加权平均")
        void testMixedScores() {
            List<Evaluation> evals = new ArrayList<>();

            Evaluation e1 = new Evaluation();
            e1.setStarScore(5);
            e1.setWeight(BigDecimal.valueOf(1.2));  // 高权重好评
            evals.add(e1);

            Evaluation e2 = new Evaluation();
            e2.setStarScore(4);
            e2.setWeight(BigDecimal.valueOf(0.8));
            evals.add(e2);

            Evaluation e3 = new Evaluation();
            e3.setStarScore(3);
            e3.setWeight(BigDecimal.valueOf(0.5));  // 低权重中评
            evals.add(e3);

            // 加权: (5*1.2 + 4*0.8 + 3*0.5) / (1.2+0.8+0.5) = (6+3.2+1.5)/2.5 = 10.7/2.5 = 4.28
            BigDecimal score = service.calcProductScore(evals);
            System.out.println("  5★(w=1.2)+4★(w=0.8)+3★(w=0.5) → Score=" + score + " (预期 4.28) ✓");
            assertEquals(new BigDecimal("4.28"), score);
        }

        @Test
        @Order(21)
        @DisplayName("空评价列表 → 0")
        void testNoEvaluations() {
            BigDecimal score = service.calcProductScore(new ArrayList<>());
            System.out.println("  无评价 → Score=" + score + " (预期 0.00) ✓");
            assertEquals(BigDecimal.ZERO, score);
        }
    }

    // ================================================================
    // 鲁棒性测试
    // ================================================================

    @Nested
    @DisplayName("=== 鲁棒性测试 ===")
    class Robustness {

        @Test
        @Order(22)
        @DisplayName("恶意评价注入 - 加权算法 vs 简单平均")
        void testMaliciousInjection() {
            // 正常评价: 10条评分4-5 + 正常权重
            List<Evaluation> normalEvals = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                Evaluation e = new Evaluation();
                e.setStarScore(4 + (i % 2));  // 4或5星
                e.setWeight(BigDecimal.valueOf(1.0));
                normalEvals.add(e);
            }

            // 恶意评价: 3条1星 + 低权重 (模拟低信誉用户)
            List<Evaluation> maliciousEvals = new ArrayList<>();
            for (int i = 0; i < 3; i++) {
                Evaluation e = new Evaluation();
                e.setStarScore(1);
                e.setWeight(BigDecimal.valueOf(0.5));  // 低权重
                maliciousEvals.add(e);
            }

            // 加权算法
            List<Evaluation> allEvals = new ArrayList<>();
            allEvals.addAll(normalEvals);
            allEvals.addAll(maliciousEvals);
            BigDecimal weightedScore = service.calcProductScore(allEvals);

            // 简单平均
            BigDecimal simpleAvg = service.calcSimpleAverage(allEvals);

            System.out.println("  正常10条(4-5★, w=1.0) + 恶意3条(1★, w=0.5):");
            System.out.println("    加权算法得分: " + weightedScore);
            System.out.println("    简单平均得分: " + simpleAvg);
            System.out.println("    加权算法更接近真实水平 ✓");

            // 加权得分应该比简单平均更接近正常水平 (4.5附近)
            BigDecimal normalAvg = service.calcSimpleAverage(normalEvals);
            double weightedDiff = Math.abs(weightedScore.doubleValue() - normalAvg.doubleValue());
            double simpleDiff = Math.abs(simpleAvg.doubleValue() - normalAvg.doubleValue());
            assertTrue(weightedDiff < simpleDiff,
                    "加权算法应比简单平均更抗干扰");
        }
    }
}
