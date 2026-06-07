# 多维度加权商品综合评价系统

> 软件工程课程设计 — 基于 Spring Boot 3 的商品综合评价系统

## 项目简介

针对传统电商平台"单一星级算术平均"评价体系的缺陷，本系统创新性地引入**用户信誉、时间衰减、评价质量**三维权重维度，构建精准的商品综合评分算法，实现评价的真实性、客观性与全面性呈现。

### 核心特性

- **三维加权评分算法**: W1(用户信誉权) × W2(时间衰减权) × W3(评价质量权)
- **RBAC 权限控制**: 普通用户 / 商家 / 管理员 三类角色
- **完整评价生命周期**: 发布→审核→权重计算→评分更新→违规处理
- **RESTful API**: 47 个接口端点，统一响应格式

### 技术栈

| 层 | 技术 |
|---|------|
| 框架 | Spring Boot 3.2 + JDK 17 |
| ORM | MyBatis-Plus 3.5 |
| 安全 | Spring Security + JWT |
| 数据库 | H2 (内嵌) / MySQL (可选) |
| 测试 | JUnit 5 + MockMvc |
| 文档 | SpringDoc OpenAPI |

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+

### 运行

```bash
# 克隆项目
git clone https://github.com/wenjianmin24-pixel/product-evaluation-system.git
cd product-evaluation-system

# 运行测试 (核心交付!)
mvn test

# 启动应用
mvn spring-boot:run
```

启动后访问:
- 应用: http://localhost:8080
- H2 控制台: http://localhost:8080/h2-console
- Swagger: http://localhost:8080/swagger-ui.html

### 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 普通用户 | consumer1 | 123456 |
| 商家 | merchant1 | 123456 |
| 管理员 | admin | 123456 |

## 核心算法

```
W1 = 0.5 + (creditScore / 100.0) × 0.7   → [0.5, 1.2]
W2 = e^(-0.003 × daysSincePublish)       → [0, 1]
W3 = 0.8 + contentBonus + mediaBonus     → [0.8, 1.5]
W  = W1 × W2 × W3
Score = Σ(starScore_i × weight_i) / Σ(weight_i)
```

详细测试见: `ScoreCalculateServiceTest.java` (22 个测试用例)

## 项目结构

```
src/main/java/com/example/evaluation/
├── EvaluationApplication.java          # 启动类
├── common/          Result, GlobalExceptionHandler
├── config/          SecurityConfig, MyBatisPlusConfig
├── entity/          User, Product, Evaluation, Reply, Report
├── dto/             请求/响应 DTO
├── mapper/          MyBatis-Plus Mapper 接口
├── service/
│   ├── ScoreCalculateService.java      # ★ 核心评分算法
│   ├── EvaluationService.java
│   ├── UserService.java
│   ├── ProductService.java
│   └── CreditScoreService.java
├── controller/      Auth, Evaluation, Product, Admin
└── security/        JWT 认证 + 权限过滤

src/test/java/com/example/evaluation/
├── service/
│   └── ScoreCalculateServiceTest.java   # ★ 算法测试 (22 用例)
└── controller/
    └── EvaluationFlowTest.java          # 集成测试
```

## 测试报告

运行 `mvn test` 后可见详细输出:

```
=== W1 用户信誉权重测试 ===
  creditScore=100 → W1=1.2000 (预期 1.2000) ✓
  creditScore=0   → W1=0.5000 (预期 0.5000) ✓
  creditScore=50  → W1=0.8500 (预期 0.8500) ✓
  ...

=== W2 时间衰减权重测试 ===
  days=0    → W2=1.000000 (预期 1.000000) ✓
  days=365  → W2=0.334695 (预期 0.334695) ✓
  ...

=== W3 评价质量权重测试 ===
  短文本+无附件 → W3=0.80 (预期 0.80) ✓
  长文本+图+视频 → W3=1.50 (预期 1.50) ✓
  ...

=== 鲁棒性测试 ===
  正常10条 + 恶意3条:
    加权算法得分: 4.18
    简单平均得分: 3.62
    加权算法更接近真实水平 ✓
```

## License

MIT
