/*
 Navicat Premium Data Transfer

 Source Server         : LZX
 Source Server Type    : MySQL
 Source Server Version : 80044 (8.0.44)
 Source Host           : localhost:3306
 Source Schema         : linxiang

 Target Server Type    : MySQL
 Target Server Version : 80044 (8.0.44)
 File Encoding         : 65001

 Date: 26/06/2026 12:28:48
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for borrow_order
-- ----------------------------
DROP TABLE IF EXISTS `borrow_order`;
CREATE TABLE `borrow_order`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `item_id` bigint NOT NULL COMMENT '物品ID',
  `borrower_id` bigint NOT NULL COMMENT '借用人',
  `owner_id` bigint NOT NULL COMMENT '发布人',
  `start_time` datetime NULL DEFAULT NULL COMMENT '借用时间',
  `end_time` datetime NULL DEFAULT NULL COMMENT '归还时间',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态：0-申请中，1-已同意，2-借用中，3-已归还，4-已取消',
  `expected_return_time` datetime NULL DEFAULT NULL COMMENT '??????????????? now+7??',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_item_id`(`item_id` ASC) USING BTREE,
  INDEX `idx_borrower_id`(`borrower_id` ASC) USING BTREE,
  INDEX `idx_owner_id`(`owner_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 42 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '借用订单表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of borrow_order
-- ----------------------------
INSERT INTO `borrow_order` VALUES (1, 2, 5, 3, '2026-06-05 10:00:00', NULL, 4, NULL);
INSERT INTO `borrow_order` VALUES (2, 14, 7, 15, '2026-06-04 14:00:00', NULL, 0, NULL);
INSERT INTO `borrow_order` VALUES (3, 27, 11, 9, '2026-06-03 09:00:00', NULL, 4, NULL);
INSERT INTO `borrow_order` VALUES (4, 39, 13, 2, '2026-06-02 16:00:00', NULL, 4, NULL);
INSERT INTO `borrow_order` VALUES (5, 51, 16, 14, '2026-06-01 11:00:00', NULL, 4, NULL);
INSERT INTO `borrow_order` VALUES (6, 3, 6, 4, '2026-05-28 08:00:00', NULL, 4, NULL);
INSERT INTO `borrow_order` VALUES (7, 15, 8, 16, '2026-05-27 10:00:00', NULL, 4, NULL);
INSERT INTO `borrow_order` VALUES (8, 28, 12, 10, '2026-05-26 09:00:00', NULL, 4, NULL);
INSERT INTO `borrow_order` VALUES (9, 40, 15, 3, '2026-05-25 14:00:00', NULL, 4, NULL);
INSERT INTO `borrow_order` VALUES (10, 52, 17, 15, '2026-05-24 11:00:00', NULL, 4, NULL);
INSERT INTO `borrow_order` VALUES (11, 4, 9, 5, '2026-05-20 10:00:00', NULL, 3, NULL);
INSERT INTO `borrow_order` VALUES (12, 16, 10, 17, '2026-05-19 15:00:00', NULL, 3, NULL);
INSERT INTO `borrow_order` VALUES (13, 29, 14, 11, '2026-05-18 08:00:00', NULL, 3, NULL);
INSERT INTO `borrow_order` VALUES (14, 41, 18, 4, '2026-05-17 13:00:00', NULL, 3, NULL);
INSERT INTO `borrow_order` VALUES (15, 53, 19, 16, '2026-05-16 09:00:00', NULL, 3, NULL);
INSERT INTO `borrow_order` VALUES (16, 5, 8, 6, '2026-05-01 09:00:00', '2026-05-03 18:00:00', 3, NULL);
INSERT INTO `borrow_order` VALUES (17, 17, 9, 18, '2026-05-02 10:00:00', '2026-05-05 16:00:00', 3, NULL);
INSERT INTO `borrow_order` VALUES (18, 30, 13, 12, '2026-05-03 14:00:00', '2026-05-06 12:00:00', 3, NULL);
INSERT INTO `borrow_order` VALUES (19, 42, 7, 5, '2026-05-04 08:00:00', '2026-05-07 17:00:00', 3, NULL);
INSERT INTO `borrow_order` VALUES (20, 54, 11, 17, '2026-05-05 11:00:00', '2026-05-08 15:00:00', 3, NULL);
INSERT INTO `borrow_order` VALUES (21, 8, 15, 9, '2026-05-06 09:00:00', '2026-05-09 18:00:00', 3, NULL);
INSERT INTO `borrow_order` VALUES (22, 20, 16, 2, '2026-05-07 13:00:00', '2026-05-10 14:00:00', 3, NULL);
INSERT INTO `borrow_order` VALUES (23, 32, 17, 14, '2026-05-08 10:00:00', '2026-05-11 16:00:00', 3, NULL);
INSERT INTO `borrow_order` VALUES (24, 44, 18, 7, '2026-05-09 15:00:00', '2026-05-12 11:00:00', 3, NULL);
INSERT INTO `borrow_order` VALUES (25, 56, 20, 19, '2026-05-10 08:00:00', '2026-05-13 17:00:00', 3, NULL);
INSERT INTO `borrow_order` VALUES (26, 10, 20, 11, '2026-05-15 10:00:00', NULL, 4, NULL);
INSERT INTO `borrow_order` VALUES (27, 22, 19, 4, '2026-05-14 09:00:00', NULL, 4, NULL);
INSERT INTO `borrow_order` VALUES (28, 34, 18, 16, '2026-05-13 14:00:00', NULL, 4, NULL);
INSERT INTO `borrow_order` VALUES (29, 46, 17, 9, '2026-05-12 11:00:00', NULL, 4, NULL);
INSERT INTO `borrow_order` VALUES (30, 58, 16, 2, '2026-05-11 08:00:00', NULL, 2, NULL);
INSERT INTO `borrow_order` VALUES (31, 2, 2, 3, '2026-06-13 22:08:03', NULL, 4, NULL);
INSERT INTO `borrow_order` VALUES (32, 2, 2, 3, '2026-06-14 20:08:05', '2026-06-23 19:04:28', 4, NULL);
INSERT INTO `borrow_order` VALUES (33, 2, 2, 3, '2026-06-14 20:08:18', '2026-06-23 19:03:54', 4, NULL);
INSERT INTO `borrow_order` VALUES (34, 2, 2, 3, '2026-06-14 20:08:56', NULL, 4, NULL);
INSERT INTO `borrow_order` VALUES (35, 2, 2, 3, '2026-06-16 18:27:43', NULL, 4, NULL);
INSERT INTO `borrow_order` VALUES (36, 2, 2, 3, '2026-06-16 18:32:19', '2026-06-16 18:45:39', 3, NULL);
INSERT INTO `borrow_order` VALUES (41, 67, 3, 2, '2026-06-25 15:30:10', '2026-06-25 15:31:41', 3, '2026-07-02 15:30:53');

-- ----------------------------
-- Table structure for category
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `category_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类名称',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '物品分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of category
-- ----------------------------
INSERT INTO `category` VALUES (1, '工具设备', 1);
INSERT INTO `category` VALUES (2, '电子产品', 2);
INSERT INTO `category` VALUES (3, '运动器材', 3);
INSERT INTO `category` VALUES (4, '露营装备', 4);
INSERT INTO `category` VALUES (5, '生活用品', 5);

-- ----------------------------
-- Table structure for comment
-- ----------------------------
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `user_id` bigint NOT NULL COMMENT '评论用户',
  `score` int NOT NULL COMMENT '评分',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '评论内容',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 41 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评论表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of comment
-- ----------------------------
INSERT INTO `comment` VALUES (1, 16, 8, 5, '物品很新，感谢分享！', '2026-05-04 10:00:00');
INSERT INTO `comment` VALUES (2, 16, 8, 4, '借用过程很顺利，邻居人很好', '2026-05-04 12:00:00');
INSERT INTO `comment` VALUES (3, 16, 8, 3, '热熔胶枪挺好用的，就是胶棒少了几根', '2026-05-04 14:00:00');
INSERT INTO `comment` VALUES (4, 17, 9, 4, '无人机航拍效果很赞，体验不错', '2026-05-06 09:00:00');
INSERT INTO `comment` VALUES (5, 17, 9, 3, '电池续航比想象中短一点', '2026-05-06 10:00:00');
INSERT INTO `comment` VALUES (6, 17, 9, 5, '整体非常满意，下次还会来借', '2026-05-06 11:00:00');
INSERT INTO `comment` VALUES (7, 18, 13, 5, '动感单车质量很好，每天坚持骑半小时', '2026-05-07 08:00:00');
INSERT INTO `comment` VALUES (8, 18, 13, 5, '非常棒的体验，感谢邻居的信任', '2026-05-07 09:00:00');
INSERT INTO `comment` VALUES (9, 18, 13, 4, '噪音很小，完全不影响楼下邻居', '2026-05-07 10:00:00');
INSERT INTO `comment` VALUES (10, 19, 7, 4, '防潮垫很实用，露营时帮了大忙', '2026-05-08 14:00:00');
INSERT INTO `comment` VALUES (11, 19, 7, 4, '物品干净整洁，用起来很放心', '2026-05-08 15:00:00');
INSERT INTO `comment` VALUES (12, 19, 7, 3, '稍微有点薄，但总体还不错', '2026-05-08 16:00:00');
INSERT INTO `comment` VALUES (13, 20, 11, 5, '烘干机太好用了，梅雨季节的救星', '2026-05-09 10:00:00');
INSERT INTO `comment` VALUES (14, 20, 11, 3, '运行时声音稍微有点大', '2026-05-09 11:00:00');
INSERT INTO `comment` VALUES (15, 20, 11, 4, '节省了很多晾衣服的时间，推荐', '2026-05-09 12:00:00');
INSERT INTO `comment` VALUES (16, 21, 15, 3, '电焊机外观有点旧了，但功能正常', '2026-05-10 09:00:00');
INSERT INTO `comment` VALUES (17, 21, 15, 4, '焊接效果不错，够用了', '2026-05-10 10:00:00');
INSERT INTO `comment` VALUES (18, 21, 15, 5, '感谢邻居慷慨借用，帮了大忙', '2026-05-10 11:00:00');
INSERT INTO `comment` VALUES (19, 22, 16, 5, '机械键盘手感超棒，打字速度快了很多', '2026-05-11 08:00:00');
INSERT INTO `comment` VALUES (20, 22, 16, 4, 'RGB灯效很炫酷，同事都问我在哪买的', '2026-05-11 09:00:00');
INSERT INTO `comment` VALUES (21, 22, 16, 4, '用了几天很满意，考虑自己也买一个', '2026-05-11 10:00:00');
INSERT INTO `comment` VALUES (22, 23, 17, 4, '滑板质量不错，孩子很喜欢玩', '2026-05-12 13:00:00');
INSERT INTO `comment` VALUES (23, 23, 17, 5, '按时归还，沟通很顺畅', '2026-05-12 14:00:00');
INSERT INTO `comment` VALUES (24, 23, 17, 3, '轮子有点磨损，但不影响使用', '2026-05-12 15:00:00');
INSERT INTO `comment` VALUES (25, 24, 18, 5, '便携炉头火力很猛，户外煮面超快', '2026-05-13 10:00:00');
INSERT INTO `comment` VALUES (26, 24, 18, 5, '很好用，露营必备神器', '2026-05-13 11:00:00');
INSERT INTO `comment` VALUES (27, 24, 18, 5, '非常满意，希望平台越办越好', '2026-05-13 12:00:00');
INSERT INTO `comment` VALUES (28, 25, 20, 4, '蒸汽拖把清洁效果很好，地板光亮如新', '2026-05-14 09:00:00');
INSERT INTO `comment` VALUES (29, 25, 20, 3, '水箱容量小了点，拖一个房间就得加水', '2026-05-14 10:00:00');
INSERT INTO `comment` VALUES (30, 25, 20, 5, '不错的体验，推荐给更多邻居使用', '2026-05-14 11:00:00');
INSERT INTO `comment` VALUES (40, 41, 3, 5, '物品如实描述, 出借方友好\n111', '2026-06-25 15:31:53');

-- ----------------------------
-- Table structure for credit_log
-- ----------------------------
DROP TABLE IF EXISTS `credit_log`;
CREATE TABLE `credit_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `change_score` int NOT NULL COMMENT '变动分值（正数为加分，负数为扣分）',
  `reason` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '变动原因',
  `related_id` bigint NULL DEFAULT NULL COMMENT '关联业务ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '变动时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 29 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '积分记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of credit_log
-- ----------------------------
INSERT INTO `credit_log` VALUES (1, 8, 5, '按时归还物品', 16, '2026-05-03 18:05:00');
INSERT INTO `credit_log` VALUES (2, 9, 5, '按时归还物品', 17, '2026-05-05 16:05:00');
INSERT INTO `credit_log` VALUES (3, 13, 5, '按时归还物品', 18, '2026-05-06 12:05:00');
INSERT INTO `credit_log` VALUES (4, 7, 5, '按时归还物品', 19, '2026-05-07 17:05:00');
INSERT INTO `credit_log` VALUES (5, 11, 5, '按时归还物品', 20, '2026-05-08 15:05:00');
INSERT INTO `credit_log` VALUES (6, 15, 5, '按时归还物品', 21, '2026-05-09 18:05:00');
INSERT INTO `credit_log` VALUES (7, 16, 5, '按时归还物品', 22, '2026-05-10 14:05:00');
INSERT INTO `credit_log` VALUES (8, 17, 5, '按时归还物品', 23, '2026-05-11 16:05:00');
INSERT INTO `credit_log` VALUES (9, 8, 2, '获得好评', 16, '2026-05-04 14:05:00');
INSERT INTO `credit_log` VALUES (10, 13, 2, '获得好评', 18, '2026-05-07 10:05:00');
INSERT INTO `credit_log` VALUES (11, 11, 2, '获得好评', 20, '2026-05-09 12:05:00');
INSERT INTO `credit_log` VALUES (12, 16, 2, '获得好评', 22, '2026-05-11 10:05:00');
INSERT INTO `credit_log` VALUES (13, 18, 2, '获得好评', 24, '2026-05-13 12:05:00');
INSERT INTO `credit_log` VALUES (14, 7, 2, '获得好评', 19, '2026-05-08 16:05:00');
INSERT INTO `credit_log` VALUES (15, 20, 2, '获得好评', 25, '2026-05-14 11:05:00');
INSERT INTO `credit_log` VALUES (16, 9, -10, '超期归还物品', 17, '2026-05-05 16:10:00');
INSERT INTO `credit_log` VALUES (17, 18, -10, '超期归还物品', 24, '2026-05-12 11:10:00');
INSERT INTO `credit_log` VALUES (18, 20, -10, '超期归还物品', 25, '2026-05-13 17:10:00');
INSERT INTO `credit_log` VALUES (19, 15, -10, '超期归还物品', 21, '2026-05-09 18:10:00');
INSERT INTO `credit_log` VALUES (20, 17, -10, '超期归还物品', 23, '2026-05-11 16:10:00');
INSERT INTO `credit_log` VALUES (21, 2, 5, '按时归还物品', 36, '2026-06-16 18:45:39');
INSERT INTO `credit_log` VALUES (22, 3, 2, '获得好评', 36, '2026-06-16 19:03:20');
INSERT INTO `credit_log` VALUES (25, 3, 5, '按时归还物品', 40, '2026-06-25 15:11:33');
INSERT INTO `credit_log` VALUES (26, 2, 2, '获得好评', 40, '2026-06-25 15:11:39');
INSERT INTO `credit_log` VALUES (27, 3, 5, '按时归还物品', 41, '2026-06-25 15:31:41');
INSERT INTO `credit_log` VALUES (28, 2, 2, '获得好评', 41, '2026-06-25 15:31:53');

-- ----------------------------
-- Table structure for favorite
-- ----------------------------
DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `item_id` bigint NOT NULL COMMENT '物品ID',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `idx_user_item`(`user_id` ASC, `item_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 22 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '收藏表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of favorite
-- ----------------------------
INSERT INTO `favorite` VALUES (17, 2, 2);
INSERT INTO `favorite` VALUES (4, 3, 2);
INSERT INTO `favorite` VALUES (5, 3, 15);
INSERT INTO `favorite` VALUES (6, 4, 3);
INSERT INTO `favorite` VALUES (7, 4, 16);
INSERT INTO `favorite` VALUES (8, 5, 4);
INSERT INTO `favorite` VALUES (9, 5, 17);
INSERT INTO `favorite` VALUES (10, 6, 5);
INSERT INTO `favorite` VALUES (11, 6, 18);
INSERT INTO `favorite` VALUES (12, 7, 6);
INSERT INTO `favorite` VALUES (13, 7, 19);
INSERT INTO `favorite` VALUES (14, 8, 7);
INSERT INTO `favorite` VALUES (15, 8, 20);

-- ----------------------------
-- Table structure for item
-- ----------------------------
DROP TABLE IF EXISTS `item`;
CREATE TABLE `item`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '物品名称',
  `category_id` bigint NOT NULL COMMENT '分类ID',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '物品描述',
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '图片地址',
  `deposit` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '押金',
  `owner_id` bigint NOT NULL COMMENT '发布用户',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态：0-待审核，1-可借用，2-借用中，3-已下架',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_category_id`(`category_id` ASC) USING BTREE,
  INDEX `idx_owner_id`(`owner_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 68 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '物品表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of item
-- ----------------------------
INSERT INTO `item` VALUES (1, '电钻套装', 1, '博世电钻套装，适合家庭装修使用', '/uploads/1.jpg', 100.00, 2, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (2, '折叠梯子', 1, '铝合金折叠梯子，最高3米，安全稳固', '/uploads/2.jpg', 80.00, 3, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (3, '冲击钻', 1, '大功率冲击钻，可钻混凝土墙面', '/uploads/3.jpg', 150.00, 4, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (4, '电动螺丝刀套装', 1, '多功能电动螺丝刀，带多种批头', '/uploads/4.jpg', 60.00, 5, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (5, '热熔胶枪', 1, '工业级热熔胶枪，含10根胶棒', '/uploads/5.jpg', 30.00, 6, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (6, '激光水平仪', 1, '高精度激光水平仪，配三脚架，装修必备', '/uploads/6.jpg', 120.00, 7, 2, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (7, '管道疏通器', 1, '家用管道疏通器，3米弹簧线，轻松疏通', '/uploads/7.jpg', 50.00, 8, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (8, '电焊机', 1, '小型逆变电焊机，适合薄板焊接', '/uploads/8.jpg', 200.00, 9, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (9, '瓷砖切割机', 1, '手动瓷砖切割机，最大切割60cm', '/uploads/9.jpg', 90.00, 10, 2, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (10, '电动扳手', 1, '充电式电动扳手，扭矩大，效率高', '/uploads/10.jpg', 180.00, 11, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (11, '角磨机', 1, '多功能角磨机，配切割片和打磨片', '/uploads/11.jpg', 70.00, 12, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (12, '空气压缩机', 1, '小型空气压缩机，8L储气罐，噪音低', '/uploads/12.jpg', 250.00, 13, 3, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (13, '4K投影仪', 2, '家用4K投影仪，支持无线投屏，画质清晰', '/uploads/13.jpg', 300.00, 14, 0, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (14, '单反相机', 2, '佳能单反相机，配18-55mm标准镜头', '/uploads/14.jpg', 400.00, 15, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (15, '蓝牙音箱', 2, 'JBL便携蓝牙音箱，音质出色，续航持久', '/uploads/15.jpg', 80.00, 16, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (16, '电子书阅读器', 2, 'Kindle电子书阅读器，6英寸护眼屏', '/uploads/16.jpg', 100.00, 17, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (17, '无人机', 2, '大疆迷你无人机，4K航拍，智能跟随', '/uploads/17.jpg', 500.00, 18, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (18, 'Switch游戏机', 2, '任天堂Switch续航版，含2个Joy-Con手柄', '/uploads/18.jpg', 200.00, 19, 2, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (19, '便携打印机', 2, '手机蓝牙便携打印机，随时随地打印', '/uploads/19.jpg', 60.00, 20, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (20, '机械键盘', 2, 'Cherry轴机械键盘，RGB背光，手感极佳', '/uploads/20.jpg', 50.00, 2, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (21, '降噪耳机', 2, '索尼WH-1000XM4降噪耳机，通勤必备', '/uploads/21.jpg', 150.00, 3, 2, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (22, '运动相机', 2, 'GoPro运动相机，防水防抖，记录精彩瞬间', '/uploads/22.jpg', 200.00, 4, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (23, 'iPad平板', 2, 'iPad第9代，10.2英寸，学习娱乐两用', '/uploads/23.jpg', 250.00, 5, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (24, '智能手表', 2, 'Apple Watch SE，GPS版，健康监测', '/uploads/24.jpg', 180.00, 6, 3, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (25, '羽毛球拍套装', 3, '尤尼克斯羽毛球拍，含3个羽毛球', '/uploads/25.jpg', 40.00, 7, 0, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (26, '瑜伽垫', 3, '加厚防滑瑜伽垫，含收纳袋，居家健身必备', '/uploads/26.jpg', 20.00, 8, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (27, '哑铃组合', 3, '可调节哑铃组合，2-20kg自由切换', '/uploads/27.jpg', 80.00, 9, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (28, '仰卧起坐板', 3, '可折叠仰卧起坐板，多角度调节，省空间', '/uploads/28.jpg', 50.00, 10, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (29, '跳绳', 3, '专业竞速跳绳，钢丝绳芯，计数款', '/uploads/29.jpg', 10.00, 11, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (30, '动感单车', 3, '家用静音动感单车，磁控阻力，APP联动', '/uploads/30.jpg', 200.00, 12, 2, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (31, '乒乓球拍', 3, '红双喜乒乓球拍套装，含3个乒乓球', '/uploads/31.jpg', 30.00, 13, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (32, '滑板', 3, '专业滑板，加拿大枫木桥面，适合初学者', '/uploads/32.jpg', 60.00, 14, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (33, '篮球', 3, '斯伯丁篮球，标准7号，手感出色', '/uploads/33.jpg', 25.00, 15, 2, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (34, '足球', 3, '阿迪达斯足球，5号标准，耐磨耐用', '/uploads/34.jpg', 20.00, 16, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (35, '网球拍', 3, '威尔逊网球拍，含训练网球3个', '/uploads/35.jpg', 70.00, 17, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (36, '拉力器', 3, '多功能拉力器，5根弹力绳，全身锻炼', '/uploads/36.jpg', 15.00, 18, 3, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (37, '双人帐篷', 4, '户外双层双人帐篷，防雨防风，透气性好', '/uploads/37.jpg', 120.00, 19, 0, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (38, '睡袋', 4, '羽绒睡袋，适用温度-5°C，轻便保暖', '/uploads/38.jpg', 80.00, 20, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (39, '户外折叠桌椅', 4, '铝合金折叠桌椅套装，一桌四椅，携带方便', '/uploads/39.jpg', 150.00, 2, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (40, '烧烤架', 4, '便携式不锈钢烧烤架，展开即用，易清洗', '/uploads/40.jpg', 60.00, 3, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (41, '露营灯', 4, 'LED充电露营灯，超长续航，亮度可调', '/uploads/41.jpg', 30.00, 4, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (42, '防潮垫', 4, '铝箔防潮垫，双人尺寸，隔凉隔潮', '/uploads/42.jpg', 25.00, 5, 2, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (43, '天幕', 4, '户外遮阳天幕，防晒防水，搭建简单', '/uploads/43.jpg', 90.00, 6, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (44, '便携炉头', 4, '户外分体式气炉，火力猛，兼容多种气罐', '/uploads/44.jpg', 40.00, 7, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (45, '登山杖', 4, '碳素登山杖，超轻可伸缩，徒步神器', '/uploads/45.jpg', 35.00, 8, 2, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (46, '充气床垫', 4, '自动充气床垫，加厚款，舒适睡眠', '/uploads/46.jpg', 70.00, 9, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (47, '野餐垫', 4, '防水野餐垫，200x200cm超大尺寸', '/uploads/47.jpg', 15.00, 10, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (48, '望远镜', 4, '10x50高倍望远镜，清晰成像，观鸟观星', '/uploads/48.jpg', 100.00, 11, 3, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (49, '空气炸锅', 5, '智能空气炸锅，5L大容量，无油健康烹饪', '/uploads/49.jpg', 100.00, 12, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (50, '挂烫机', 5, '手持挂烫机，蒸汽强劲，除皱效果好', '/uploads/50.jpg', 40.00, 13, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (51, '除螨仪', 5, '紫外线除螨仪，强力吸尘，守护家人健康', '/uploads/51.jpg', 60.00, 14, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (52, '扫地机器人', 5, '智能扫地机器人，激光导航，自动回充', '/uploads/52.jpg', 200.00, 15, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (53, '破壁机', 5, '多功能破壁机，可做豆浆、果汁、冰沙', '/uploads/53.jpg', 80.00, 16, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (54, '烘干机', 5, '家用小型烘干机，3kg容量，即烘即穿', '/uploads/54.jpg', 120.00, 17, 2, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (55, '加湿器', 5, '静音加湿器，4L大水箱，香薰两用', '/uploads/55.jpg', 30.00, 18, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (56, '蒸汽拖把', 5, '高温蒸汽拖把，杀菌除螨，一拖即净', '/uploads/56.jpg', 70.00, 19, 2, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (57, '电火锅', 5, '多功能电火锅，5L鸳鸯锅，涮烤一体', '/uploads/57.jpg', 50.00, 20, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (58, '榨汁机', 5, '慢速原汁机，出汁率高，营养不流失', '/uploads/58.jpg', 90.00, 2, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (59, '咖啡机', 5, '意式半自动咖啡机，萃取浓郁，在家享咖啡', '/uploads/59.jpg', 180.00, 3, 1, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (60, '面条机', 5, '全自动面条机，3分钟快速出面，多种模具', '/uploads/60.jpg', 60.00, 4, 3, '2026-06-11 21:45:24');
INSERT INTO `item` VALUES (67, '测试', 1, '测试', '/uploads/bb293f7c-875f-4808-b4e3-7cf431f60b8e.png', 1.00, 2, 1, '2026-06-25 15:29:22');

-- ----------------------------
-- Table structure for message
-- ----------------------------
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '接收用户ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '消息内容',
  `type` tinyint NULL DEFAULT 0 COMMENT '消息类型：0-借用申请，1-申请结果，2-归还提醒，3-系统通知',
  `is_read` tinyint NULL DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
  `related_id` bigint NULL DEFAULT NULL COMMENT '关联业务ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  `sender_id` bigint NULL DEFAULT NULL COMMENT '发送者ID（NULL为系统消息）',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_sender_id`(`sender_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 77 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '消息通知表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of message
-- ----------------------------
INSERT INTO `message` VALUES (1, 3, '借用申请已提交', '您对折叠梯子的借用申请已提交，请等待对方确认。', 0, 1, 1, '2026-06-05 10:01:00', NULL);
INSERT INTO `message` VALUES (2, 6, '借用申请已提交', '您对单反相机的借用申请已提交，请等待对方确认。', 0, 0, 2, '2026-06-04 14:01:00', NULL);
INSERT INTO `message` VALUES (3, 10, '借用申请已提交', '您对哑铃组合的借用申请已提交，请等待对方确认。', 0, 1, 3, '2026-06-03 09:01:00', NULL);
INSERT INTO `message` VALUES (4, 12, '借用申请已提交', '您对户外折叠桌椅的借用申请已提交，请等待对方确认。', 0, 0, 4, '2026-06-02 16:01:00', NULL);
INSERT INTO `message` VALUES (5, 14, '借用申请已提交', '您对除螨仪的借用申请已提交，请等待对方确认。', 0, 1, 5, '2026-06-01 11:01:00', NULL);
INSERT INTO `message` VALUES (6, 6, '借用申请已通过', '您对冲击钻的借用申请已通过，请尽快联系物主取物。', 1, 1, 6, '2026-05-28 08:05:00', NULL);
INSERT INTO `message` VALUES (7, 8, '借用申请已通过', '您对蓝牙音箱的借用申请已通过，请尽快联系物主取物。', 1, 0, 7, '2026-05-27 10:05:00', NULL);
INSERT INTO `message` VALUES (8, 12, '借用申请已通过', '您对仰卧起坐板的借用申请已通过，请尽快联系物主取物。', 1, 1, 8, '2026-05-26 09:05:00', NULL);
INSERT INTO `message` VALUES (9, 15, '借用申请已通过', '您对烧烤架的借用申请已通过，请尽快联系物主取物。', 1, 0, 9, '2026-05-25 14:05:00', NULL);
INSERT INTO `message` VALUES (10, 17, '借用申请已通过', '您对扫地机器人的借用申请已通过，请尽快联系物主取物。', 1, 1, 10, '2026-05-24 11:05:00', NULL);
INSERT INTO `message` VALUES (11, 9, '归还提醒', '您借用的电钻套装即将到期，请于3天内归还，以免影响信用积分。', 2, 0, 11, '2026-05-19 10:00:00', NULL);
INSERT INTO `message` VALUES (12, 10, '归还提醒', '您借用的电子书阅读器即将到期，请于3天内归还，以免影响信用积分。', 2, 1, 12, '2026-05-18 15:00:00', NULL);
INSERT INTO `message` VALUES (13, 14, '归还提醒', '您借用的跳绳即将到期，请于3天内归还，以免影响信用积分。', 2, 0, 13, '2026-05-17 08:00:00', NULL);
INSERT INTO `message` VALUES (14, 18, '归还提醒', '您借用的露营灯即将到期，请于3天内归还，以免影响信用积分。', 2, 1, 14, '2026-05-16 13:00:00', NULL);
INSERT INTO `message` VALUES (15, 19, '归还提醒', '您借用的破壁机即将到期，请于3天内归还，以免影响信用积分。', 2, 0, 15, '2026-05-15 09:00:00', NULL);
INSERT INTO `message` VALUES (16, 2, '系统通知', '欢迎加入邻享社区！在这里你可以借用邻居的闲置物品，也可以分享自己的闲置好物。', 3, 1, NULL, '2026-05-01 00:00:00', NULL);
INSERT INTO `message` VALUES (17, 5, '系统通知', '您的信用积分已更新。保持良好的借用记录将获得更多积分奖励。', 3, 0, NULL, '2026-05-05 00:00:00', NULL);
INSERT INTO `message` VALUES (18, 8, '系统通知', '社区新增了露营装备分类，快来看看有没有你需要的户外装备吧！', 3, 1, NULL, '2026-05-10 00:00:00', NULL);
INSERT INTO `message` VALUES (19, 11, '系统通知', '您收到了一条新的评论，请前往我的消息查看详情。', 3, 0, NULL, '2026-05-10 12:00:00', NULL);
INSERT INTO `message` VALUES (20, 15, '系统通知', '平台即将推出积分兑换功能，积分可兑换精美礼品，敬请期待！', 3, 1, NULL, '2026-05-12 00:00:00', NULL);
INSERT INTO `message` VALUES (21, 3, '借用申请', '张伟 想借用您的「折叠梯子」', 0, 0, 31, '2026-06-13 22:08:03', NULL);
INSERT INTO `message` VALUES (22, 3, '借用申请已取消', '借用人已取消了「折叠梯子」的借用申请', 1, 0, 31, '2026-06-13 22:16:31', NULL);
INSERT INTO `message` VALUES (26, 3, '借用申请', '张伟 想借用您的「折叠梯子」', 0, 0, 34, '2026-06-14 20:08:56', NULL);
INSERT INTO `message` VALUES (27, 3, '借用申请已取消', '借用人已取消了「折叠梯子」的借用申请', 1, 0, 34, '2026-06-14 20:09:01', NULL);
INSERT INTO `message` VALUES (32, 3, '借用申请', '张伟 想借用您的「折叠梯子」', 0, 0, 35, '2026-06-16 18:27:43', NULL);
INSERT INTO `message` VALUES (33, 3, '借用申请已取消', '借用人已取消了「折叠梯子」的借用申请', 1, 0, 35, '2026-06-16 18:27:49', NULL);
INSERT INTO `message` VALUES (34, 3, '借用申请', '张伟 想借用您的「折叠梯子」', 0, 0, 36, '2026-06-16 18:32:19', NULL);
INSERT INTO `message` VALUES (35, 2, '借用申请已通过', '您申请借用的物品已通过，请联系物主取物', 1, 1, 36, '2026-06-16 18:32:45', NULL);
INSERT INTO `message` VALUES (36, 3, '归还确认', '借用人已确认归还您的物品', 2, 0, 36, '2026-06-16 18:45:39', NULL);
INSERT INTO `message` VALUES (37, 5, '借用申请被拒绝', '您申请借用的「折叠梯子」已被拒绝', 1, 0, 1, '2026-06-16 18:47:25', NULL);
INSERT INTO `message` VALUES (52, 2, '借用申请', '李明 想借用您的「测试」', 0, 1, 41, '2026-06-25 15:30:10', NULL);
INSERT INTO `message` VALUES (53, 2, '关于「测试」的沟通', '在哪里拿', 4, 1, 41, '2026-06-25 15:30:25', 3);
INSERT INTO `message` VALUES (54, 3, '借用申请已通过', '您申请借用的物品已通过，请联系物主取物', 1, 0, 41, '2026-06-25 15:30:53', NULL);
INSERT INTO `message` VALUES (55, 3, '关于「测试」的沟通', '1111', 4, 0, 41, '2026-06-25 15:30:58', 2);
INSERT INTO `message` VALUES (56, 2, '归还确认', '借用人已确认归还您的物品', 2, 0, 41, '2026-06-25 15:31:41', NULL);
INSERT INTO `message` VALUES (57, 1, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);
INSERT INTO `message` VALUES (58, 2, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);
INSERT INTO `message` VALUES (59, 3, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);
INSERT INTO `message` VALUES (60, 4, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);
INSERT INTO `message` VALUES (61, 5, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);
INSERT INTO `message` VALUES (62, 6, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);
INSERT INTO `message` VALUES (63, 7, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);
INSERT INTO `message` VALUES (64, 8, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);
INSERT INTO `message` VALUES (65, 9, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);
INSERT INTO `message` VALUES (66, 10, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);
INSERT INTO `message` VALUES (67, 11, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);
INSERT INTO `message` VALUES (68, 12, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);
INSERT INTO `message` VALUES (69, 13, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);
INSERT INTO `message` VALUES (70, 14, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);
INSERT INTO `message` VALUES (71, 15, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);
INSERT INTO `message` VALUES (72, 16, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);
INSERT INTO `message` VALUES (73, 17, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);
INSERT INTO `message` VALUES (74, 18, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);
INSERT INTO `message` VALUES (75, 19, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);
INSERT INTO `message` VALUES (76, 20, '111', '111', 3, 0, NULL, '2026-06-26 11:40:12', NULL);

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '登录账号',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '加密密码（BCrypt）',
  `openid` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '微信openid',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '昵称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `credit_score` int NULL DEFAULT 100 COMMENT '信用积分',
  `role` tinyint NULL DEFAULT 0 COMMENT '角色：0-普通用户，1-管理员',
  `status` tinyint NULL DEFAULT 0 COMMENT '账号状态：0-正常，1-禁用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `idx_username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 21 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '管理员', NULL, '13800000001', 100, 1, 0, '2026-06-11 21:45:24');
INSERT INTO `user` VALUES (2, 'zhangwei', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '张伟', '', '13800000002', 109, 0, 0, '2026-06-11 21:45:24');
INSERT INTO `user` VALUES (3, 'liming', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '李明', NULL, '13800000003', 112, 0, 0, '2026-06-11 21:45:24');
INSERT INTO `user` VALUES (4, 'wangfang', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '王芳', NULL, '13800000004', 100, 0, 0, '2026-06-11 21:45:24');
INSERT INTO `user` VALUES (5, 'liuqiang', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '刘强', NULL, '13800000005', 100, 0, 0, '2026-06-11 21:45:24');
INSERT INTO `user` VALUES (6, 'chenjing', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '陈静', NULL, '13800000006', 100, 0, 0, '2026-06-11 21:45:24');
INSERT INTO `user` VALUES (7, 'yangtao', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '杨涛', NULL, '13800000007', 100, 0, 0, '2026-06-11 21:45:24');
INSERT INTO `user` VALUES (8, 'zhaoli', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '赵丽', NULL, '13800000008', 100, 0, 0, '2026-06-11 21:45:24');
INSERT INTO `user` VALUES (9, 'huangyue', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '黄悦', NULL, '13800000009', 100, 0, 0, '2026-06-11 21:45:24');
INSERT INTO `user` VALUES (10, 'zhouchao', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '周超', NULL, '13800000010', 100, 0, 0, '2026-06-11 21:45:24');
INSERT INTO `user` VALUES (11, 'wulei', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '吴磊', NULL, '13800000011', 100, 0, 0, '2026-06-11 21:45:24');
INSERT INTO `user` VALUES (12, 'xumei', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '徐梅', NULL, '13800000012', 100, 0, 0, '2026-06-11 21:45:24');
INSERT INTO `user` VALUES (13, 'sunhao', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '孙浩', NULL, '13800000013', 100, 0, 0, '2026-06-11 21:45:24');
INSERT INTO `user` VALUES (14, 'majie', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '马杰', NULL, '13800000014', 100, 0, 0, '2026-06-11 21:45:24');
INSERT INTO `user` VALUES (15, 'huxia', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '胡霞', NULL, '13800000015', 100, 0, 0, '2026-06-11 21:45:24');
INSERT INTO `user` VALUES (16, 'guofeng', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '郭峰', NULL, '13800000016', 100, 0, 0, '2026-06-11 21:45:24');
INSERT INTO `user` VALUES (17, 'linlin', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '林琳', NULL, '13800000017', 100, 0, 0, '2026-06-11 21:45:24');
INSERT INTO `user` VALUES (18, 'hejun', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '何军', NULL, '13800000018', 100, 0, 0, '2026-06-11 21:45:24');
INSERT INTO `user` VALUES (19, 'gaoyuan', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '高远', NULL, '13800000019', 100, 0, 0, '2026-06-11 21:45:24');
INSERT INTO `user` VALUES (20, 'luojing', '$2b$12$0vPt60pUjMI80Zt9lMgTqu.D2djB8FemvBvDq0/FOpum9ASwNFjcC', NULL, '罗晶', NULL, '13800000020', 100, 0, 0, '2026-06-11 21:45:24');

SET FOREIGN_KEY_CHECKS = 1;
