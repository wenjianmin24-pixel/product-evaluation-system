-- ============================================================
-- 测试种子数据
-- 密码均为 "123456" BCrypt 加密结果
-- ============================================================

-- 用户: 普通消费者 (信誉分分层)
INSERT INTO sys_user (user_id, username, password, role, credit_score) VALUES
(1,  'consumer1',  '$2b$12$9KQRWJ.MgoGiRsQF0fiEZOSC.CtesJlwCbFQCS4KaDOvP.s3tANB2', 0, 100),
(2,  'consumer2',  '$2b$12$9KQRWJ.MgoGiRsQF0fiEZOSC.CtesJlwCbFQCS4KaDOvP.s3tANB2', 0, 75),
(3,  'consumer3',  '$2b$12$9KQRWJ.MgoGiRsQF0fiEZOSC.CtesJlwCbFQCS4KaDOvP.s3tANB2', 0, 50),
(4,  'consumer4',  '$2b$12$9KQRWJ.MgoGiRsQF0fiEZOSC.CtesJlwCbFQCS4KaDOvP.s3tANB2', 0, 25),
(5,  'consumer5',  '$2b$12$9KQRWJ.MgoGiRsQF0fiEZOSC.CtesJlwCbFQCS4KaDOvP.s3tANB2', 0, 0);

-- 用户: 商家
INSERT INTO sys_user (user_id, username, password, role, credit_score) VALUES
(10, 'merchant1', '$2b$12$9KQRWJ.MgoGiRsQF0fiEZOSC.CtesJlwCbFQCS4KaDOvP.s3tANB2', 1, 100),
(11, 'merchant2', '$2b$12$9KQRWJ.MgoGiRsQF0fiEZOSC.CtesJlwCbFQCS4KaDOvP.s3tANB2', 1, 100);

-- 用户: 管理员
INSERT INTO sys_user (user_id, username, password, role, credit_score) VALUES
(99, 'admin', '$2b$12$9KQRWJ.MgoGiRsQF0fiEZOSC.CtesJlwCbFQCS4KaDOvP.s3tANB2', 2, 100);

-- 商品: 已上架
INSERT INTO product (product_id, merchant_id, product_name, category_id, price, description, status, comprehensive_score) VALUES
(1, 10, '高品质蓝牙耳机',          1, 299.00, '降噪蓝牙耳机，续航30小时，Hi-Fi音质',                   1, 0.00),
(2, 10, '轻薄笔记本电脑',          2, 5999.00, '14寸2K屏，i7处理器，16G内存，512G固态',             1, 0.00),
(3, 11, '纯棉男士T恤',            3, 89.00, '100%精梳棉，透气舒适，多色可选',                     1, 0.00),
(4, 11, '智能运动手环',            1, 199.00, '心率监测，血氧检测，IP68防水，14天续航',             1, 0.00),
(5, 11, '有机绿茶礼盒装',         4, 158.00, '明前龙井，250g礼盒装，送礼佳品',                    1, 0.00);

-- 评价: 已审核通过 (不同用户、不同时间、不同质量)
INSERT INTO product_evaluation (evaluation_id, product_id, user_id, star_score, content, img_urls, like_count, reply_count, status, weight) VALUES
-- 商品1: 蓝牙耳机 (高质量评价)
(1,  1, 1, 5, '音质非常出色，降噪效果堪比千元级产品。佩戴舒适，续航确实能达到30小时，非常满意！'.repeat(2), 'img_earphone_1.jpg', 35, 8, 1, 0.0000),
(2,  1, 2, 4, '整体不错，低音表现很好。不过耳罩有点小，戴久了略有不适。'.repeat(1), 'img_earphone_2.jpg', 12, 3, 1, 0.0000),
(3,  1, 3, 5, '性价比很高，做工精细。'.repeat(1), '', 5, 1, 1, 0.0000),
-- 商品2: 笔记本电脑 (丰富评价)
(4,  2, 1, 5, '运行速度极快，屏幕素质顶级。剪视频完全没问题，轻薄便携，出差利器！'.repeat(3), 'img_laptop_1.jpg,img_laptop_2.jpg', 88, 15, 1, 0.0000),
(5,  2, 2, 4, '性能不错，但风扇声音稍大。键盘手感一般，建议外接机械键盘使用。'.repeat(2), 'img_laptop_3.jpg', 20, 5, 1, 0.0000),
(6,  2, 4, 3, '还行吧，这个价位算是中规中矩。'.repeat(1), '', 3, 0, 1, 0.0000),
-- 商品3: T恤 (简单评价)
(7,  3, 2, 5, '面料很舒服，版型正，洗了不缩水不掉色。'.repeat(1), 'img_tshirt_1.jpg', 15, 2, 1, 0.0000),
(8,  3, 5, 4, '挺好的。'.repeat(1), '', 2, 1, 1, 0.0000),
-- 商品4: 手环 (多样评价)
(9,  4, 3, 4, '功能齐全，心率监测比较准。续航比宣传的略短，大约10天左右。'.repeat(2), 'img_band_1.jpg', 25, 6, 1, 0.0000),
(10, 4, 1, 5, '非常实用的运动伴侣！防水测试通过，游泳戴着完全没问题。'.repeat(2), 'img_band_2.jpg,img_band_3.jpg', 42, 9, 1, 0.0000),
(11, 4, 4, 2, '屏幕太小了，老人家用着不方便。'.repeat(1), '', 1, 0, 1, 0.0000),
-- 商品5: 茶叶 (中等评价)
(12, 5, 1, 5, '茶叶品质很高，泡出来清香扑鼻。包装精美，送人很有面子。'.repeat(2), 'img_tea_1.jpg', 18, 3, 1, 0.0000),
(13, 5, 2, 4, '味道不错，但是价格偏贵。'.repeat(1), '', 8, 2, 1, 0.0000),
(14, 5, 3, 3, '一般般吧，和超市买的差别不大。'.repeat(1), '', 3, 0, 1, 0.0000);

-- 评价: 待审核 (用于测试审核流程)
INSERT INTO product_evaluation (evaluation_id, product_id, user_id, star_score, content, status, weight) VALUES
(15, 1, 2, 5, '新买的耳机，正在体验中，先给个好评！'.repeat(1), 0, 0.0000),
(16, 2, 3, 4, '用了两周，整体满意。'.repeat(1), 0, 0.0000);

-- 评价: 审核驳回 (含违规内容示例)
INSERT INTO product_evaluation (evaluation_id, product_id, user_id, star_score, content, status, weight) VALUES
(17, 1, 5, 1, '垃圾产品不要买'.repeat(1), 2, 0.0000),
(18, 3, 4, 1, '单纯差评，没有理由'.repeat(1), 2, 0.0000);
