-- TutorHub 家长宣传站 数据库迁移脚本
USE tutorhub;

-- 老师表：简历相关字段
ALTER TABLE `teacher`
  ADD COLUMN `bio`         VARCHAR(1000) DEFAULT NULL COMMENT '简历介绍（家长端展示）' AFTER `commission_rate`,
  ADD COLUMN `teach_years` INT           DEFAULT NULL COMMENT '教龄（年）' AFTER `bio`,
  ADD COLUMN `photo_url`   VARCHAR(255)  DEFAULT NULL COMMENT '照片URL' AFTER `teach_years`,
  ADD COLUMN `show_public` TINYINT       NOT NULL DEFAULT 0 COMMENT '是否在家长端展示：1是 0否' AFTER `photo_url`;

-- 站点宣传设置（键值表）
CREATE TABLE IF NOT EXISTS `site_setting` (
  `id`            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `setting_key`   VARCHAR(64) NOT NULL COMMENT '配置键',
  `setting_value` TEXT        DEFAULT NULL COMMENT '配置值',
  `updated_at`    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_key` (`setting_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='站点宣传设置';

INSERT IGNORE INTO `site_setting` (`setting_key`, `setting_value`) VALUES
('brandName', 'TutorHub 家教'),
('intro', '专注中小学一对一上门家教。严选本地优秀师资，课前沟通需求、课中及时反馈、课后跟踪效果，让每一节课都看得见进步。'),
('phone', ''),
('wechat', ''),
('qrCodeUrl', '');

-- 给两位示例老师补上简历并开启对外展示（方便立即预览家长端效果）
UPDATE `teacher` SET
  `bio` = '数学与应用数学专业，5 年初高中数学一对一教学经验，擅长中考冲刺与思维训练，所带学生平均提分 20+。',
  `teach_years` = 5,
  `show_public` = 1
WHERE `id` = 1;

UPDATE `teacher` SET
  `bio` = '英语专业八级，3 年初中英语辅导经验，擅长语法体系梳理与口语训练，讲课风格亲切耐心。',
  `teach_years` = 3,
  `show_public` = 1
WHERE `id` = 2;
