-- TutorHub 家长账号体系迁移脚本
USE tutorhub;

CREATE TABLE IF NOT EXISTS `parent_user` (
  `id`         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`   VARCHAR(64) NOT NULL COMMENT '登录账号（手机号）',
  `password`   VARCHAR(64) NOT NULL COMMENT 'BCrypt 加密后的密码',
  `nickname`   VARCHAR(64) DEFAULT NULL COMMENT '昵称',
  `created_at` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='家长用户（只读浏览）';
