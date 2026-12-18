-- TutorHub 家长最近登录时间 迁移脚本
USE tutorhub;

ALTER TABLE `parent_user`
  ADD COLUMN `last_login_at` DATETIME DEFAULT NULL COMMENT '最近登录时间' AFTER `created_at`;
