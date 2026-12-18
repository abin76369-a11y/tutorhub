-- TutorHub 家教管家 数据库初始化脚本
-- 使用：mysql -u root -p < sql/init.sql

CREATE DATABASE IF NOT EXISTS tutorhub DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tutorhub;

-- 管理员（单管理员系统）
CREATE TABLE IF NOT EXISTS `admin_user` (
  `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`   VARCHAR(64)  NOT NULL COMMENT '登录名',
  `password`   VARCHAR(64)  NOT NULL COMMENT 'BCrypt 加密后的密码',
  `nickname`   VARCHAR(64)  DEFAULT NULL COMMENT '昵称',
  `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员';

-- 家长用户（注册登录后只读浏览家长端）
CREATE TABLE IF NOT EXISTS `parent_user` (
  `id`         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`   VARCHAR(64) NOT NULL COMMENT '登录账号（手机号）',
  `password`   VARCHAR(64) NOT NULL COMMENT 'BCrypt 加密后的密码',
  `nickname`   VARCHAR(64) DEFAULT NULL COMMENT '昵称',
  `created_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `last_login_at` DATETIME DEFAULT NULL COMMENT '最近登录时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='家长用户（只读浏览）';

-- 老师
CREATE TABLE IF NOT EXISTS `teacher` (
  `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`            VARCHAR(64)   NOT NULL COMMENT '姓名',
  `phone`           VARCHAR(20)   DEFAULT NULL COMMENT '电话',
  `subjects`        VARCHAR(255)  DEFAULT NULL COMMENT '教授科目，逗号分隔',
  `hourly_rate`     DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '老师课时费（元/小时）',
  `commission_rate` DECIMAL(5,2)  NOT NULL DEFAULT 0 COMMENT '抽成比例（%），用于学费经手模式',
  `bio`             VARCHAR(1000) DEFAULT NULL COMMENT '简历介绍（家长端展示）',
  `teach_years`     INT           DEFAULT NULL COMMENT '教龄（年）',
  `photo_url`       VARCHAR(255)  DEFAULT NULL COMMENT '照片URL',
  `show_public`     TINYINT       NOT NULL DEFAULT 0 COMMENT '是否在家长端展示：1是 0否',
  `status`          TINYINT       NOT NULL DEFAULT 1 COMMENT '1在职 0离职',
  `notes`           VARCHAR(500)  DEFAULT NULL COMMENT '备注',
  `created_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='老师';

-- 站点宣传设置（键值表）
CREATE TABLE IF NOT EXISTS `site_setting` (
  `id`            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `setting_key`   VARCHAR(64) NOT NULL COMMENT '配置键',
  `setting_value` TEXT        DEFAULT NULL COMMENT '配置值',
  `updated_at`    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_key` (`setting_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='站点宣传设置';

-- 学生
CREATE TABLE IF NOT EXISTS `student` (
  `id`            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name`          VARCHAR(64)   NOT NULL COMMENT '姓名',
  `grade`         VARCHAR(20)   DEFAULT NULL COMMENT '年级',
  `school`        VARCHAR(100)  DEFAULT NULL COMMENT '学校',
  `subjects`      VARCHAR(255)  DEFAULT NULL COMMENT '所需科目，逗号分隔',
  `address`       VARCHAR(255)  DEFAULT NULL COMMENT '上门地址',
  `parent_name`   VARCHAR(64)   DEFAULT NULL COMMENT '家长姓名',
  `parent_phone`  VARCHAR(20)   DEFAULT NULL COMMENT '家长电话',
  `billing_type`  VARCHAR(20)   NOT NULL DEFAULT 'PLATFORM' COMMENT '收费模式：PLATFORM学费经手 / DIRECT家长直付老师',
  `fee_per_hour`  DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '学费标准（元/小时）',
  `status`        VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE' COMMENT 'ACTIVE在读 / PAUSED停课 / FINISHED结课',
  `notes`         VARCHAR(500)  DEFAULT NULL COMMENT '备注',
  `created_at`    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生';

-- 每周固定排课
CREATE TABLE IF NOT EXISTS `lesson_slot` (
  `id`               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `student_id`       BIGINT       NOT NULL COMMENT '学生ID',
  `teacher_id`       BIGINT       NOT NULL COMMENT '老师ID',
  `subject`          VARCHAR(50)  NOT NULL COMMENT '科目',
  `weekday`          TINYINT      NOT NULL COMMENT '星期几：1周一 ~ 7周日',
  `start_time`       TIME         NOT NULL COMMENT '开始时间',
  `duration_minutes` INT          NOT NULL DEFAULT 120 COMMENT '时长（分钟）',
  `created_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_weekday` (`weekday`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='每周排课';

-- 课时记录
CREATE TABLE IF NOT EXISTS `lesson_record` (
  `id`           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `student_id`   BIGINT        NOT NULL COMMENT '学生ID',
  `teacher_id`   BIGINT        NOT NULL COMMENT '老师ID',
  `subject`      VARCHAR(50)   NOT NULL COMMENT '科目',
  `lesson_date`  DATE          NOT NULL COMMENT '上课日期',
  `hours`        DECIMAL(4,1)  NOT NULL DEFAULT 2 COMMENT '课时（小时）',
  `status`       VARCHAR(20)   NOT NULL DEFAULT 'DONE' COMMENT 'DONE正常 / LEAVE请假 / MAKEUP补课',
  `student_fee`  DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '应收学费快照（PLATFORM模式才有值）',
  `teacher_fee`  DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '应付老师快照（PLATFORM模式才有值）',
  `notes`        VARCHAR(255)  DEFAULT NULL COMMENT '备注',
  `created_at`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_date` (`lesson_date`),
  KEY `idx_teacher` (`teacher_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课时记录';

-- 收入流水（学费/介绍费）
CREATE TABLE IF NOT EXISTS `fee_record` (
  `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `student_id`  BIGINT        NOT NULL COMMENT '学生ID',
  `type`        VARCHAR(20)   NOT NULL COMMENT 'TUITION学费 / COMMISSION介绍费',
  `amount`      DECIMAL(10,2) NOT NULL COMMENT '金额（元）',
  `paid_date`   DATE          NOT NULL COMMENT '收款日期',
  `period_desc` VARCHAR(100)  DEFAULT NULL COMMENT '对应周期说明，如 2026年11月',
  `notes`       VARCHAR(255)  DEFAULT NULL COMMENT '备注',
  `created_at`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_paid_date` (`paid_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收入流水';

-- 老师月度结算单
CREATE TABLE IF NOT EXISTS `settlement` (
  `id`           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `teacher_id`   BIGINT        NOT NULL COMMENT '老师ID',
  `month`        VARCHAR(7)    NOT NULL COMMENT '结算月份，如 2026-11',
  `total_hours`  DECIMAL(6,1)  NOT NULL DEFAULT 0 COMMENT '总课时（小时）',
  `amount`       DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '应付金额（元）',
  `status`       VARCHAR(20)   NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING未结 / SETTLED已结',
  `settled_date` DATE          DEFAULT NULL COMMENT '结清日期',
  `created_at`   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_teacher_month` (`teacher_id`, `month`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='老师结算单';

-- ============ 种子数据 ============

-- 管理员：admin / admin123
INSERT INTO `admin_user` (`username`, `password`, `nickname`) VALUES
('admin', '$2a$10$ZrCi9bX7Q9ZBkA8pUXnVDee6FosnOQuFF1sQ0q0quVh45gkbdUXpO', '管理员')
ON DUPLICATE KEY UPDATE `nickname` = VALUES(`nickname`);

-- 示例老师
INSERT INTO `teacher` (`name`, `phone`, `subjects`, `hourly_rate`, `commission_rate`, `bio`, `teach_years`, `show_public`, `status`, `notes`) VALUES
('张老师', '13800000001', '数学,物理', 60.00, 20.00, '数学与应用数学专业，5 年初高中数学一对一教学经验，擅长中考冲刺与思维训练，所带学生平均提分 20+。', 5, 1, 1, '示例数据：擅长初高中数学'),
('李老师', '13800000002', '英语', 70.00, 25.00, '英语专业八级，3 年初中英语辅导经验，擅长语法体系梳理与口语训练，讲课风格亲切耐心。', 3, 1, 1, '示例数据：英语专业八级')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- 站点宣传设置默认值
INSERT IGNORE INTO `site_setting` (`setting_key`, `setting_value`) VALUES
('brandName', 'TutorHub 家教'),
('intro', '专注中小学一对一上门家教。严选本地优秀师资，课前沟通需求、课中及时反馈、课后跟踪效果，让每一节课都看得见进步。'),
('phone', ''),
('wechat', ''),
('qrCodeUrl', '');

-- 示例学生
INSERT INTO `student` (`name`, `grade`, `school`, `subjects`, `address`, `parent_name`, `parent_phone`, `billing_type`, `fee_per_hour`, `status`, `notes`) VALUES
('小明', '初二', '邓州市一初中', '数学,物理', '花洲街道阳光花园 3-2-101', '王女士', '13900000001', 'PLATFORM', 100.00, 'ACTIVE', '示例数据：学费经手模式'),
('小红', '初三', '邓州市实验中学', '英语', '古城街道书香苑 6-1-502', '李先生', '13900000002', 'DIRECT', 0.00, 'ACTIVE', '示例数据：家长直付老师，只收介绍费')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);
