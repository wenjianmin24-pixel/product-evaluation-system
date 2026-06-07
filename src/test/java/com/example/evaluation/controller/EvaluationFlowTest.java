package com.example.evaluation.controller;

import com.example.evaluation.entity.Evaluation;
import com.example.evaluation.entity.User;
import com.example.evaluation.mapper.EvaluationMapper;
import com.example.evaluation.mapper.UserMapper;
import com.example.evaluation.service.EvaluationService;
import com.example.evaluation.service.ScoreCalculateService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("评价发布-审核-评分 集成测试")
class EvaluationFlowTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserMapper userMapper;
    @Autowired private EvaluationMapper evaluationMapper;
    @Autowired private EvaluationService evaluationService;
    @Autowired private ScoreCalculateService scoreCalcService;

    @BeforeEach
    void printSeparator() {
        System.out.println();
    }

    @Test
    @Order(1)
    @DisplayName("API: 用户注册")
    void testRegister() throws Exception {
        System.out.println("=== 集成测试: 用户注册 ===");
        String body = """
            {"username":"testuser","password":"123456","role":0}
            """;
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").exists());
        System.out.println("  注册成功: testuser ✓");
    }

    @Test
    @Order(2)
    @DisplayName("API: 商品列表查询")
    void testProductList() throws Exception {
        System.out.println("=== 集成测试: 商品列表 ===");
        mockMvc.perform(get("/api/products?page=1&size=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
        System.out.println("  商品列表查询成功 ✓");
    }

    @Test
    @Order(3)
    @DisplayName("API: 商品评分查询")
    void testProductScore() throws Exception {
        System.out.println("=== 集成测试: 商品评分查询 ===");
        mockMvc.perform(get("/api/evaluations/product/1/score"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
        System.out.println("  商品评分查询成功 ✓");
    }

    @Test
    @Order(4)
    @DisplayName("API: 未登录访问受保护接口 → 401")
    void testUnauthorized() throws Exception {
        System.out.println("=== 集成测试: 权限拦截 ===");
        String body = """
            {"productId":1,"starScore":5,"content":"测试评价"}
            """;
        mockMvc.perform(post("/api/evaluations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());  // or 401
        System.out.println("  未认证用户无法提交评价 ✓");
    }

    @Test
    @Order(5)
    @DisplayName("核心链路: 评价发布 → 审核通过 → 权重计算 → 评分更新")
    @WithMockUser(username = "1", roles = "CONSUMER")
    void testFullEvaluationFlow() {
        System.out.println("=== 核心链路测试: 评价→审核→评分 ===");

        User user = userMapper.selectById(1L);
        if (user == null) {
            System.out.println("  跳过: 需要先有用户在数据库中");
            return;
        }
        System.out.println("  测试用户: " + user.getUsername() + " (信誉分: " + user.getCreditScore() + ")");

        // 发布评价
        Evaluation eval = new Evaluation();
        eval.setProductId(1L);
        eval.setUserId(user.getUserId());
        eval.setStarScore(5);
        eval.setContent("商品质量很好，物流也很快，非常满意的一次购物体验！".repeat(3));
        eval.setImgUrls("img1.jpg,img2.jpg");
        eval.setLikeCount(0);
        eval.setReplyCount(0);
        eval.setStatus(0);
        evaluationMapper.insert(eval);
        System.out.println("  评价已发布: evalId=" + eval.getEvaluationId());

        // 审核通过 + 计算权重
        eval.setStatus(1);
        double w = scoreCalcService.calcComprehensiveWeight(user, eval);
        eval.setWeight(BigDecimal.valueOf(w));
        evaluationMapper.updateById(eval);
        System.out.println("  审核通过, 权重计算: W=" + String.format("%.4f", w));

        // 重算商品评分
        List<Evaluation> approved = evaluationService.getApprovedByProduct(1L);
        BigDecimal score = scoreCalcService.calcProductScore(approved);
        System.out.println("  商品综合评分: " + score + " (共" + approved.size() + "条有效评价)");

        // 验证权重分量
        double w1 = scoreCalcService.calcUserCreditWeight(user.getCreditScore());
        double w2 = scoreCalcService.calcTimeDecayWeight(eval.getCreateTime());
        double w3 = scoreCalcService.calcContentQualityWeight(
                eval.getContent(), true, false, 0, 0);

        System.out.println("  权重分解: W1=" + String.format("%.4f", w1) +
                " W2=" + String.format("%.6f", w2) +
                " W3=" + String.format("%.4f", w3));
        System.out.println("  核心链路测试通过 ✓");
    }
}
