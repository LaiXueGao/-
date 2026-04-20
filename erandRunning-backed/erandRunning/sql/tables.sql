-- Database Schema for Erand Running User API
-- ----------------------------
-- 1. 用户表 (users)
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `openid` VARCHAR(64) DEFAULT NULL COMMENT '微信OpenID',
  `nickname` VARCHAR(64) DEFAULT NULL COMMENT '用户昵称',
  `password` VARCHAR(255) DEFAULT NULL COMMENT '密码',
  `avatar_url` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `email` VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
  `gender` TINYINT(1) DEFAULT '0' COMMENT '性别 0:未知 1:男 2:女',
  `birthday` DATE DEFAULT NULL COMMENT '生日',
  `school` VARCHAR(100) DEFAULT NULL COMMENT '学校名称',
  `campus` VARCHAR(100) DEFAULT NULL COMMENT '校区名称',
  `student_id` VARCHAR(32) DEFAULT NULL COMMENT '学号',
  `balance` DECIMAL(10,2) DEFAULT '0.00' COMMENT '余额',
  `wechat_bound` TINYINT(1) DEFAULT '0' COMMENT '是否绑定微信 0:否 1:是',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`),
  UNIQUE KEY `uk_openid` (`openid`),
  KEY `idx_school` (`school`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 2. 地址表 (addresses)
-- ----------------------------
DROP TABLE IF EXISTS `addresses`;
CREATE TABLE `addresses` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '用户ID',
  `contact_name` VARCHAR(64) NOT NULL COMMENT '联系人姓名',
  `contact_phone` VARCHAR(20) NOT NULL COMMENT '联系电话',
  `address_name` VARCHAR(100) DEFAULT NULL COMMENT '地址名称(如:宿舍5栋)',
  `province` VARCHAR(32) DEFAULT NULL COMMENT '省',
  `city` VARCHAR(32) DEFAULT NULL COMMENT '市',
  `district` VARCHAR(32) DEFAULT NULL COMMENT '区',
  `detail_address` VARCHAR(255) NOT NULL COMMENT '详细地址',
  `latitude` DECIMAL(10,6) DEFAULT NULL COMMENT '纬度',
  `longitude` DECIMAL(10,6) DEFAULT NULL COMMENT '经度',
  `is_default` TINYINT(1) DEFAULT '0' COMMENT '是否默认地址',
  `type` TINYINT(1) DEFAULT '0' COMMENT '类型 0:通用 1:取件 2:送达',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地址表';

-- ----------------------------
-- 3. 订单表 (orders)
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '订单号',
  `user_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '下单用户ID',
  `runner_id` BIGINT(20) UNSIGNED DEFAULT NULL COMMENT '接单跑腿ID',
  `service_type` TINYINT(4) NOT NULL DEFAULT '1' COMMENT '服务类型 1:帮我买 2:取快递 3:其它',
  `status` TINYINT(4) NOT NULL DEFAULT '1' COMMENT '状态 1:待接单 2:已接单 3:已取件 4:已送达 5:已取消',
  `pickup_address_json` TEXT COMMENT '取件地址快照JSON',
  `delivery_address_json` TEXT COMMENT '送达地址快照JSON',
  `pickup_lat` DECIMAL(10,6) DEFAULT NULL COMMENT '取件纬度',
  `pickup_lng` DECIMAL(10,6) DEFAULT NULL COMMENT '取件经度',
  `delivery_lat` DECIMAL(10,6) DEFAULT NULL COMMENT '送达纬度',
  `delivery_lng` DECIMAL(10,6) DEFAULT NULL COMMENT '送达经度',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `weight` DECIMAL(5,2) DEFAULT NULL COMMENT '重量(kg)',
  `start_time` DATETIME DEFAULT NULL COMMENT '预约出发时间',
  `auto_cancel_minutes` INT(11) DEFAULT '0' COMMENT '自动取消时间(分)',
  `gender_limit` TINYINT(1) DEFAULT '0' COMMENT '性别限制 0:不限 1:男 2:女',
  `images` TEXT COMMENT '图片URL数组JSON',
  `base_fee` DECIMAL(10,2) DEFAULT '0.00' COMMENT '基础费用',
  `tip_fee` DECIMAL(10,2) DEFAULT '0.00' COMMENT '小费',
  `coupon_discount` DECIMAL(10,2) DEFAULT '0.00' COMMENT '优惠金额',
  `total_amount` DECIMAL(10,2) DEFAULT '0.00' COMMENT '总金额',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
  `accepted_at` DATETIME DEFAULT NULL COMMENT '接单时间',
  `picked_up_at` DATETIME DEFAULT NULL COMMENT '取件时间',
  `completed_at` DATETIME DEFAULT NULL COMMENT '完成时间',
  `cancelled_at` DATETIME DEFAULT NULL COMMENT '取消时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_runner_id` (`runner_id`),
  KEY `idx_status` (`status`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ----------------------------
-- 4. 订单日志表 (order_logs)
-- ----------------------------
DROP TABLE IF EXISTS `order_logs`;
CREATE TABLE `order_logs` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '订单ID',
  `status` TINYINT(4) NOT NULL COMMENT '变更后的状态',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '操作描述',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '记录时间',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单日志表';

-- ----------------------------
-- 5. 优惠券表 (coupons)
-- ----------------------------
DROP TABLE IF EXISTS `coupons`;
CREATE TABLE `coupons` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(64) NOT NULL COMMENT '优惠券名称',
  `amount` DECIMAL(8,2) NOT NULL COMMENT '优惠金额',
  `min_spend` DECIMAL(8,2) DEFAULT '0.00' COMMENT '最低消费门槛',
  `start_time` DATETIME NOT NULL COMMENT '有效期开始',
  `end_time` DATETIME NOT NULL COMMENT '有效期结束',
  `is_active` TINYINT(1) DEFAULT '1' COMMENT '是否激活',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- ----------------------------
-- 6. 用户优惠券表 (user_coupons)
-- ----------------------------
DROP TABLE IF EXISTS `user_coupons`;
CREATE TABLE `user_coupons` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '用户ID',
  `coupon_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '优惠券ID',
  `status` TINYINT(4) DEFAULT '0' COMMENT '状态 0:未使用 1:已使用 2:已过期',
  `used_order_id` BIGINT(20) UNSIGNED DEFAULT NULL COMMENT '使用的订单ID',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  `used_at` DATETIME DEFAULT NULL COMMENT '使用时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_coupon_id` (`coupon_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

-- ----------------------------
-- 7. 评价表 (reviews)
-- ----------------------------
DROP TABLE IF EXISTS `reviews`;
CREATE TABLE `reviews` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '订单ID',
  `user_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '评价人ID',
  `runner_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '被评价人ID(跑腿)',
  `star` TINYINT(4) NOT NULL DEFAULT '5' COMMENT '星级 1-5',
  `content` TEXT COMMENT '评价内容',
  `images` TEXT COMMENT '评价图片JSON',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_id` (`order_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_runner_id` (`runner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';

-- ----------------------------
-- 8. 骑手信息扩展表 (runner_profiles)
-- ----------------------------
DROP TABLE IF EXISTS `runner_profiles`;
CREATE TABLE `runner_profiles` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '关联用户ID',
  `real_name` VARCHAR(32) DEFAULT NULL COMMENT '真实姓名',
  `id_card_no` VARCHAR(20) DEFAULT NULL COMMENT '身份证号',
  `id_card_front` VARCHAR(255) DEFAULT NULL COMMENT '身份证正面URL',
  `id_card_back` VARCHAR(255) DEFAULT NULL COMMENT '身份证背面URL',
  `status` TINYINT(4) DEFAULT '0' COMMENT '状态 0:未认证 1:审核中 2:已认证 3:审核驳回',
  `level` TINYINT(4) DEFAULT '1' COMMENT '等级 1:青铜 2:白银 3:黄金 4:钻石',
  `score` DECIMAL(3,1) DEFAULT '5.0' COMMENT '综合评分',
  `total_orders` INT(11) DEFAULT '0' COMMENT '总接单数',
  `good_rate` INT(11) DEFAULT '100' COMMENT '好评率(%)',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='骑手信息扩展表';

-- ----------------------------
-- 9. 钱包变动日志表 (wallet_logs)
-- ----------------------------
DROP TABLE IF EXISTS `wallet_logs`;
CREATE TABLE `wallet_logs` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '用户ID',
  `type` TINYINT(4) NOT NULL COMMENT '类型 1:订单收入 2:提现支出 3:平台奖励 4:充值返现',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '变动金额(正负)',
  `before_balance` DECIMAL(10,2) NOT NULL COMMENT '变动前余额',
  `after_balance` DECIMAL(10,2) NOT NULL COMMENT '变动后余额',
  `related_id` BIGINT(20) UNSIGNED DEFAULT NULL COMMENT '关联ID(如订单ID,提现ID)',
  `description` VARCHAR(100) DEFAULT NULL COMMENT '描述(如:订单完成收入)',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='钱包变动日志表';

-- ----------------------------
-- 10. 提现申请表 (withdrawals)
-- ----------------------------
DROP TABLE IF EXISTS `withdrawals`;
CREATE TABLE `withdrawals` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '用户ID',
  `amount` DECIMAL(10,2) NOT NULL COMMENT '提现金额',
  `status` TINYINT(4) DEFAULT '0' COMMENT '状态 0:审核中 1:已打款 2:已驳回',
  `account_type` TINYINT(4) DEFAULT '1' COMMENT '账户类型 1:微信零钱 2:银行卡',
  `account_info` VARCHAR(255) DEFAULT NULL COMMENT '账号信息快照(姓名/卡号)',
  `reject_reason` VARCHAR(255) DEFAULT NULL COMMENT '驳回原因',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `completed_at` DATETIME DEFAULT NULL COMMENT '处理完成时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='提现申请表';

-- ----------------------------
-- 11. 投诉与售后表 (complaints)
-- ----------------------------
DROP TABLE IF EXISTS `complaints`;
CREATE TABLE `complaints` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT(20) UNSIGNED NOT NULL COMMENT '投诉人ID',
  `order_id` BIGINT(20) UNSIGNED DEFAULT NULL COMMENT '关联订单ID',
  `target_runner_id` BIGINT(20) UNSIGNED DEFAULT NULL COMMENT '被投诉骑手ID',
  `type` TINYINT(4) NOT NULL COMMENT '类型 1:配送超时 2:物品损坏 3:服务态度差 4:其他',
  `content` TEXT NOT NULL COMMENT '投诉内容',
  `images` TEXT DEFAULT NULL COMMENT '证据图片JSON',
  `status` TINYINT(4) DEFAULT '0' COMMENT '状态 0:待处理 1:处理中 2:已完成',
  `result` VARCHAR(255) DEFAULT NULL COMMENT '处理结果',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投诉与售后表';

-- ----------------------------
-- 12. 轮播图与广告配置 (banners)
-- ----------------------------
DROP TABLE IF EXISTS `banners`;
CREATE TABLE `banners` (
  `id` BIGINT(20) UNSIGNED NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(64) DEFAULT NULL COMMENT '标题',
  `image_url` VARCHAR(255) NOT NULL COMMENT '图片地址',
  `link_url` VARCHAR(255) DEFAULT NULL COMMENT '跳转链接',
  `type` TINYINT(4) DEFAULT '1' COMMENT '类型 1:首页轮播 2:弹窗广告',
  `sort` INT(11) DEFAULT '0' COMMENT '排序(越大越前)',
  `is_show` TINYINT(1) DEFAULT '1' COMMENT '是否显示',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='轮播图与广告配置';
C R E A T E   T A B L E   \ o r d e r _ c h a t _ m e s s a g e s \   ( 
     \ i d \   B I G I N T ( 2 0 )   U N S I G N E D   N O T   N U L L   A U T O _ I N C R E M E N T   C O M M E N T   ' ;N.�I D ' , 
     \ o r d e r _ i d \   B I G I N T ( 2 0 )   U N S I G N E D   N O T   N U L L   C O M M E N T   ' ��USI D ' , 
     \  r o m _ u s e r _ i d \   B I G I N T ( 2 0 )   U N S I G N E D   N O T   N U L L   C O M M E N T   ' �S��I D ' , 
     \ c o n t e n t \   T E X T   N O T   N U L L   C O M M E N T   ' �mo`�Q�[' , 
     \ m s g _ t y p e \   V A R C H A R ( 2 0 )   D E F A U L T   ' t e x t '   C O M M E N T   ' �mo`{|�W:   t e x t ,   i m a g e ' , 
     \ c r e a t e d _ a t \   D A T E T I M E   D E F A U L T   C U R R E N T _ T I M E S T A M P   C O M M E N T   ' �S��e��' , 
     P R I M A R Y   K E Y   ( \ i d \ ) , 
     K E Y   \ i d x _ o r d e r _ i d \   ( \ o r d e r _ i d \ ) , 
     K E Y   \ i d x _ f r o m _ u s e r _ i d \   ( \  r o m _ u s e r _ i d \ ) 
 )   E N G I N E = I n n o D B   D E F A U L T   C H A R S E T = u t f 8 m b 4   C O M M E N T = ' ��USJ�)Y�mo`h�' ;  
 