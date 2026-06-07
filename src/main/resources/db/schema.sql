-- ============================================================
-- 多维度加权商品综合评价系统 - 数据库 Schema
-- H2 兼容模式 (MySQL Mode)
-- ============================================================

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    user_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    username     VARCHAR(50)  NOT NULL UNIQUE,
    password     VARCHAR(100) NOT NULL,
    phone        VARCHAR(11),
    email        VARCHAR(50),
    role         TINYINT      NOT NULL DEFAULT 0 COMMENT '0-普通用户 1-商家 2-管理员',
    credit_score INT          NOT NULL DEFAULT 100 COMMENT '信誉分, 范围0-100',
    create_time  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    update_time  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    is_deleted   TINYINT      DEFAULT 0
);

-- 商品表
CREATE TABLE IF NOT EXISTS product (
    product_id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    merchant_id         BIGINT        NOT NULL,
    product_name        VARCHAR(100)  NOT NULL,
    category_id         BIGINT,
    price               DECIMAL(10,2) DEFAULT 0.00,
    description         TEXT,
    cover_img           VARCHAR(255),
    status              TINYINT       DEFAULT 0 COMMENT '0-待审核 1-已上架 2-已下架 3-审核驳回',
    comprehensive_score DECIMAL(3,2)  DEFAULT 0.00 COMMENT '综合评分 1-5',
    create_time         TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    update_time         TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    is_deleted          TINYINT       DEFAULT 0
);

-- 评价表
CREATE TABLE IF NOT EXISTS product_evaluation (
    evaluation_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id    BIGINT        NOT NULL,
    user_id       BIGINT        NOT NULL,
    star_score    TINYINT       NOT NULL COMMENT '1-5星',
    content       TEXT,
    img_urls      VARCHAR(1000) COMMENT '图片URL, 逗号分隔',
    like_count    INT           DEFAULT 0,
    reply_count   INT           DEFAULT 0,
    report_count  INT           DEFAULT 0,
    status        TINYINT       DEFAULT 0 COMMENT '0-待审核 1-审核通过 2-审核驳回',
    weight        DECIMAL(5,4)  DEFAULT 0.0000 COMMENT '评价综合权重',
    create_time   TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    update_time   TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    is_deleted    TINYINT       DEFAULT 0
);

-- 评价回复表
CREATE TABLE IF NOT EXISTS evaluation_reply (
    reply_id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    evaluation_id     BIGINT       NOT NULL,
    user_id           BIGINT       NOT NULL,
    content           VARCHAR(500) NOT NULL,
    is_merchant_reply TINYINT      DEFAULT 0 COMMENT '0-否 1-是',
    create_time       TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    is_deleted        TINYINT      DEFAULT 0
);

-- 举报表
CREATE TABLE IF NOT EXISTS evaluation_report (
    report_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    evaluation_id  BIGINT       NOT NULL,
    report_user_id BIGINT       NOT NULL,
    report_type    TINYINT      NOT NULL COMMENT '0-恶意评价 1-虚假宣传 2-违规内容 3-其他',
    report_reason  VARCHAR(500) NOT NULL,
    status         TINYINT      DEFAULT 0 COMMENT '0-待处理 1-已处理 2-驳回',
    handle_result  VARCHAR(500),
    create_time    TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    handle_time    TIMESTAMP
);

-- 索引
CREATE INDEX IF NOT EXISTS idx_eval_product_status ON product_evaluation(product_id, status);
CREATE INDEX IF NOT EXISTS idx_eval_user_id ON product_evaluation(user_id);
CREATE INDEX IF NOT EXISTS idx_product_merchant ON product(merchant_id);
CREATE INDEX IF NOT EXISTS idx_product_status ON product(status);
