/*
 Navicat Premium Data Transfer

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 50732
 Source Host           : localhost:3306
 Source Schema         : food_manager

 Target Server Type    : MySQL
 Target Server Version : 50732
 File Encoding         : 65001

 Date: 12/12/2025 20:47:09
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Create Database
-- ----------------------------
CREATE DATABASE IF NOT EXISTS `food_manager` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `food_manager`;


-- ----------------------------
-- Table structure for cart
-- ----------------------------
DROP TABLE IF EXISTS `cart`;
CREATE TABLE `cart`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `dish_id` bigint(20) NOT NULL COMMENT '菜品ID',
  `quantity` int(11) NOT NULL DEFAULT 1 COMMENT '加购数量',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '购物车表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of cart
-- ----------------------------
INSERT INTO `cart` VALUES (1, 4, 1, 1);

-- ----------------------------
-- Table structure for dining_table
-- ----------------------------
DROP TABLE IF EXISTS `dining_table`;
CREATE TABLE `dining_table`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `table_number` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '餐桌编号',
  `capacity` int(11) NOT NULL COMMENT '容纳人数',
  `status` int(11) NOT NULL DEFAULT 0 COMMENT '餐桌状态（0:空闲 1:占用 2:预订）',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_table_number`(`table_number`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '餐桌表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of dining_table
-- ----------------------------
INSERT INTO `dining_table` VALUES (1, 'A01', 4, 0);
INSERT INTO `dining_table` VALUES (2, 'A02', 4, 0);
INSERT INTO `dining_table` VALUES (3, 'B01', 2, 0);
INSERT INTO `dining_table` VALUES (4, 'B02', 2, 0);
INSERT INTO `dining_table` VALUES (5, 'C01', 8, 0);
INSERT INTO `dining_table` VALUES (6, 'C02', 8, 0);

-- ----------------------------
-- Table structure for dish
-- ----------------------------
DROP TABLE IF EXISTS `dish`;
CREATE TABLE `dish`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '菜品名称',
  `category_id` bigint(20) NOT NULL COMMENT '关联分类ID',
  `price` decimal(10, 2) NOT NULL COMMENT '销售价格',
  `image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '菜品图片地址',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '菜品描述',
  `status` int(11) NOT NULL DEFAULT 1 COMMENT '售卖状态（0:停售 1:起售）',
  `sales` int(11) NOT NULL DEFAULT 0 COMMENT '销量',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '菜品表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of dish
-- ----------------------------
INSERT INTO `dish` VALUES (1, '宫保鸡丁', 2, 38.00, '/uploads/e37096d5-552f-4863-b509-104eeeeeb99f.jpg', '经典川菜，酸甜微辣', 1, 120, '2023-11-20 10:00:00');
INSERT INTO `dish` VALUES (2, '麻婆豆腐', 2, 22.00, '/uploads/b1ddb279-0b92-4edb-8956-cc8dd2354b9e.png', '麻辣鲜香，下饭神器', 1, 85, '2023-11-20 10:00:00');
INSERT INTO `dish` VALUES (3, '拍黄瓜', 3, 12.00, '/uploads/3198ebe7-e7d7-42b7-b873-5ef7de45ef62.jpg', '清脆爽口，开胃凉菜', 1, 210, '2023-11-20 10:00:00');
INSERT INTO `dish` VALUES (4, '扬州炒饭', 4, 28.00, '/uploads/73751fdd-04de-4d14-b99c-192dc720d112.jpeg', '粒粒分明，配料丰富', 1, 150, '2023-11-20 10:00:00');
INSERT INTO `dish` VALUES (5, '可口可乐', 5, 5.00, '/uploads/10921f76-9a18-457f-879b-e57f4a00fb94.jpg', '冰镇快乐水', 1, 500, '2023-11-20 10:00:00');
INSERT INTO `dish` VALUES (6, '水煮鱼', 2, 68.00, '/uploads/5dc054fb-ccc7-460a-a106-60ddaee25898.jpg', '鱼肉滑嫩，麻辣过瘾', 1, 320, '2023-11-20 10:00:00');
INSERT INTO `dish` VALUES (7, '糖醋排骨', 2, 48.00, '/uploads/1c34bbd3-cd19-49d9-ad49-113be889ceb8.jpg', '酸甜适口，老少皆宜', 1, 180, '2023-11-20 10:00:00');
INSERT INTO `dish` VALUES (8, '鱼香肉丝', 2, 32.00, '/uploads/95d67209-9652-4d4d-aead-ee2ad2132fa7.jpg', '经典川菜，酸甜微辣，下饭神器', 1, 150, '2023-11-22 10:00:00');
INSERT INTO `dish` VALUES (9, '清蒸鲈鱼', 2, 58.00, '/uploads/a00e4d11-db4d-4684-a779-45962e58a1ac.jpg', '鲜嫩多汁，原汁原味，营养丰富', 1, 94, '2023-11-22 10:00:00');
INSERT INTO `dish` VALUES (10, '蒜蓉西兰花', 2, 22.00, '/uploads/e2115cdf-e867-4faa-bac1-f27e426cad45.jpg', '清淡爽口，健康养生', 1, 62, '2023-11-22 10:00:00');
INSERT INTO `dish` VALUES (11, '口水鸡', 3, 36.00, '/uploads/3501ea4b-fdca-4c69-b294-d0d574b66fb1.jpg', '集麻辣鲜香嫩爽于一身', 1, 131, '2023-11-22 10:00:00');
INSERT INTO `dish` VALUES (12, '皮蛋瘦肉粥', 4, 18.00, '/uploads/f7b953ec-b527-4b13-9381-901db5498189.png', '香浓软糯，暖胃暖心', 1, 220, '2023-11-22 10:00:00');
INSERT INTO `dish` VALUES (13, '虾仁蒸蛋', 2, 28.00, '/uploads/503fa538-9fe6-41ab-ada4-45c2cf83bb52.jpg', '滑嫩鲜香，入口即化', 1, 95, '2023-11-22 10:00:00');
INSERT INTO `dish` VALUES (14, '红糖冰粉', 5, 8.00, '/uploads/64f4d14d-0c19-4bd0-8f69-83ff5e7ad6d5.jpg', '解辣神器，清凉解暑', 1, 301, '2023-11-22 10:00:00');
INSERT INTO `dish` VALUES (15, '干炒牛河', 4, 26.00, '/uploads/8c7625e7-6e6b-4ae5-b378-f4e0fe4c3c01.jpeg', '粤式经典，镬气十足', 1, 162, '2023-11-22 10:00:00');
INSERT INTO `dish` VALUES (16, '鲜榨西瓜汁', 5, 15.00, '/uploads/4827132d-c5e2-4997-bb32-6f14c1455780.jpg', '新鲜现榨，清甜解渴', 1, 251, '2023-11-22 10:00:00');
INSERT INTO `dish` VALUES (17, '酸菜鱼', 2, 58.00, '/uploads/b94c59a9-33aa-4591-b120-c9afae673219.jpg', '酸辣开胃，鱼片滑嫩', 1, 110, '2023-11-22 10:00:00');

-- ----------------------------
-- Table structure for dish_category
-- ----------------------------
DROP TABLE IF EXISTS `dish_category`;
CREATE TABLE `dish_category`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '分类名称',
  `sort_order` int(11) DEFAULT 0 COMMENT '排序优先级',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '菜品分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of dish_category
-- ----------------------------
INSERT INTO `dish_category` VALUES (1, '热销推荐', 1);
INSERT INTO `dish_category` VALUES (2, '特色热菜', 2);
INSERT INTO `dish_category` VALUES (3, '爽口凉菜', 3);
INSERT INTO `dish_category` VALUES (4, '主食点心', 4);
INSERT INTO `dish_category` VALUES (5, '酒水饮料', 5);

-- ----------------------------
-- Table structure for material
-- ----------------------------
DROP TABLE IF EXISTS `material`;
CREATE TABLE `material`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '原料名称',
  `unit` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '计量单位',
  `quantity` decimal(10, 2) NOT NULL COMMENT '当前库存量',
  `warning_days` int(11) NOT NULL DEFAULT 7 COMMENT '保质期预警天数',
  `expire_date` date NOT NULL COMMENT '过期日期',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '库存原料表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of material
-- ----------------------------
INSERT INTO `material` VALUES (1, '大米', 'kg', 500.00, 30, '2024-06-01');
INSERT INTO `material` VALUES (2, '食用油', 'L', 100.00, 60, '2024-12-01');
INSERT INTO `material` VALUES (3, '鸡蛋', 'kg', 50.00, 7, '2023-11-30');
INSERT INTO `material` VALUES (4, '猪肉', 'kg', 20.00, 3, '2023-11-25');
INSERT INTO `material` VALUES (5, '白菜', 'kg', 30.00, 5, '2023-11-28');

-- ----------------------------
-- Table structure for order_detail
-- ----------------------------
DROP TABLE IF EXISTS `order_detail`;
CREATE TABLE `order_detail`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` bigint(20) NOT NULL COMMENT '关联订单ID',
  `dish_id` bigint(20) NOT NULL COMMENT '关联菜品ID',
  `quantity` int(11) NOT NULL COMMENT '购买数量',
  `price` decimal(10, 2) NOT NULL COMMENT '购买时单价',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 42 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '订单明细表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of order_detail
-- ----------------------------
INSERT INTO `order_detail` VALUES (1, 1, 1, 1, 38.00);
INSERT INTO `order_detail` VALUES (2, 1, 7, 1, 48.00);
INSERT INTO `order_detail` VALUES (3, 1, 5, 2, 5.00);
INSERT INTO `order_detail` VALUES (4, 2, 6, 1, 68.00);
INSERT INTO `order_detail` VALUES (5, 2, 4, 2, 28.00);
INSERT INTO `order_detail` VALUES (20, 10, 8, 1, 32.00);
INSERT INTO `order_detail` VALUES (21, 10, 9, 1, 58.00);
INSERT INTO `order_detail` VALUES (22, 10, 10, 1, 22.00);
INSERT INTO `order_detail` VALUES (23, 11, 9, 1, 58.00);
INSERT INTO `order_detail` VALUES (24, 11, 14, 1, 8.00);
INSERT INTO `order_detail` VALUES (25, 11, 15, 1, 26.00);
INSERT INTO `order_detail` VALUES (26, 12, 10, 1, 22.00);
INSERT INTO `order_detail` VALUES (27, 13, 8, 1, 32.00);
INSERT INTO `order_detail` VALUES (28, 13, 9, 1, 58.00);
INSERT INTO `order_detail` VALUES (29, 14, 8, 2, 32.00);
INSERT INTO `order_detail` VALUES (30, 15, 9, 1, 58.00);
INSERT INTO `order_detail` VALUES (31, 15, 14, 1, 8.00);
INSERT INTO `order_detail` VALUES (32, 15, 15, 1, 26.00);
INSERT INTO `order_detail` VALUES (33, 15, 16, 1, 15.00);
INSERT INTO `order_detail` VALUES (34, 15, 17, 1, 58.00);
INSERT INTO `order_detail` VALUES (35, 15, 11, 1, 36.00);
INSERT INTO `order_detail` VALUES (36, 15, 8, 1, 32.00);
INSERT INTO `order_detail` VALUES (37, 16, 8, 1, 32.00);
INSERT INTO `order_detail` VALUES (38, 16, 9, 1, 58.00);
INSERT INTO `order_detail` VALUES (39, 16, 15, 1, 26.00);
INSERT INTO `order_detail` VALUES (40, 16, 16, 1, 15.00);
INSERT INTO `order_detail` VALUES (41, 16, 11, 1, 36.00);

-- ----------------------------
-- Table structure for orders
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '下单用户ID',
  `table_id` bigint(20) DEFAULT NULL COMMENT '就餐餐桌ID',
  `total_amount` decimal(10, 2) NOT NULL COMMENT '订单总金额',
  `status` int(11) NOT NULL DEFAULT 0 COMMENT '状态（0:待支付 1:待制作 2:制作中 3:已出餐 4:已完成 5:已取消）',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
  `pay_time` datetime(0) DEFAULT NULL COMMENT '支付时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '订单表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of orders
-- ----------------------------
INSERT INTO `orders` VALUES (1, 2, 1, 88.00, 4, '2023-11-20 12:00:00', '2023-11-20 12:05:00');
INSERT INTO `orders` VALUES (2, 2, 2, 120.00, 4, '2023-11-21 18:00:00', '2023-11-21 18:02:00');
INSERT INTO `orders` VALUES (3, 3, 3, 45.00, 4, '2023-11-21 18:30:00', NULL);
INSERT INTO `orders` VALUES (10, 1, 2, 112.00, 4, '2025-11-22 21:32:57', '2025-11-22 21:33:01');
INSERT INTO `orders` VALUES (11, 1, 2, 92.00, 4, '2025-11-22 22:29:06', '2025-11-22 22:29:10');
INSERT INTO `orders` VALUES (12, 1, 3, 22.00, 4, '2025-11-22 22:30:12', '2025-11-22 22:30:15');
INSERT INTO `orders` VALUES (13, 1, 3, 90.00, 4, '2025-11-22 22:30:34', '2025-11-22 22:31:25');
INSERT INTO `orders` VALUES (14, 1, 3, 64.00, 4, '2025-11-22 22:34:51', '2025-11-22 22:34:54');
INSERT INTO `orders` VALUES (15, 1, 4, 233.00, 4, '2025-11-23 20:50:41', NULL);
INSERT INTO `orders` VALUES (16, 2, 2, 167.00, 4, '2025-11-23 21:09:18', '2025-11-23 21:09:21');

-- ----------------------------
-- Table structure for reservation
-- ----------------------------
DROP TABLE IF EXISTS `reservation`;
CREATE TABLE `reservation`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '预订用户ID',
  `table_id` bigint(20) NOT NULL COMMENT '预订餐桌ID',
  `reserve_time` datetime(0) NOT NULL COMMENT '预订就餐时间',
  `status` int(11) NOT NULL DEFAULT 0 COMMENT '订单状态（0:待确认 1:已确认 2:已取消）',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '预订表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of reservation
-- ----------------------------
INSERT INTO `reservation` VALUES (1, 2, 6, '2023-11-25 18:00:00', 1, '2023-11-20 10:00:00');
INSERT INTO `reservation` VALUES (2, 3, 5, '2023-11-26 19:00:00', 1, '2023-11-21 11:00:00');
INSERT INTO `reservation` VALUES (3, 4, 1, '2023-11-25 12:00:00', 2, '2023-11-21 09:00:00');
INSERT INTO `reservation` VALUES (10, 1, 2, '2025-11-14 22:55:00', 1, '2025-11-22 22:51:24');

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录账号',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录密码',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '用户昵称',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '联系电话',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '头像图片地址',
  `role` int(11) NOT NULL DEFAULT 0 COMMENT '角色标识（0:普通用户 1:管理员）',
  `create_time` datetime(0) DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '123456', '超级管理员', '13800138000', '', 1, '2023-11-20 10:00:00');
INSERT INTO `sys_user` VALUES (2, 'user01', '123456', '张三', '13900139001', '', 0, '2023-11-20 10:05:00');
INSERT INTO `sys_user` VALUES (3, 'user02', '123456', '李四', '13900139002', '', 0, '2023-11-20 11:00:00');
INSERT INTO `sys_user` VALUES (4, 'user03', '123456', '王五', '13900139003', '', 0, '2023-11-21 09:30:00');
INSERT INTO `sys_user` VALUES (5, 'user04', '123456', '赵六', '13900139004', '', 0, '2023-11-21 14:20:00');

SET FOREIGN_KEY_CHECKS = 1;
