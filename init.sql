-- ============================================
-- 情绪星系 (Mood Galaxy) 数据库初始化脚本
-- ============================================

CREATE DATABASE IF NOT EXISTS mood_galaxy DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE mood_galaxy;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `nickname` VARCHAR(50) DEFAULT '',
  `avatar` VARCHAR(500) DEFAULT '',
  `galaxy_name` VARCHAR(100) DEFAULT '我的星系',
  `is_public` TINYINT(1) DEFAULT 1,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 情绪记录表
CREATE TABLE IF NOT EXISTS `mood` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `mood_type` VARCHAR(20) NOT NULL COMMENT 'joy/love/calm/sad/angry/anxious/surprise/hope',
  `intensity` INT NOT NULL COMMENT '情绪强度 1-10',
  `note` TEXT COMMENT '情绪日记',
  `position_x` FLOAT DEFAULT 0 COMMENT '3D星系X坐标',
  `position_y` FLOAT DEFAULT 0 COMMENT '3D星系Y坐标',
  `position_z` FLOAT DEFAULT 0 COMMENT '3D星系Z坐标',
  `color` VARCHAR(20) DEFAULT '#FFD700' COMMENT '星星颜色',
  `size` FLOAT DEFAULT 1.0 COMMENT '星星大小',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_created_at` (`created_at`),
  INDEX `idx_mood_type` (`mood_type`),
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 情绪标签表
CREATE TABLE IF NOT EXISTS `mood_tag` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `mood_id` BIGINT NOT NULL,
  `tag` VARCHAR(50) NOT NULL,
  INDEX `idx_mood_id` (`mood_id`),
  FOREIGN KEY (`mood_id`) REFERENCES `mood`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 成就表
CREATE TABLE IF NOT EXISTS `achievement` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `description` VARCHAR(500) DEFAULT '',
  `icon` VARCHAR(200) DEFAULT '',
  `condition_type` VARCHAR(50) NOT NULL COMMENT 'streak/total/specific_mood',
  `condition_value` INT DEFAULT 0,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 用户成就关联表
CREATE TABLE IF NOT EXISTS `user_achievement` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `achievement_id` BIGINT NOT NULL,
  `unlocked_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY `uk_user_achievement` (`user_id`, `achievement_id`),
  FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`achievement_id`) REFERENCES `achievement`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入默认成就数据
INSERT INTO `achievement` (`name`, `description`, `icon`, `condition_type`, `condition_value`) VALUES
('初入星系', '记录第一颗情绪星星', 'star', 'total', 1),
('星河初现', '累计记录10颗星星', 'galaxy', 'total', 10),
('璀璨星云', '累计记录50颗星星', 'nebula', 'total', 50),
('星系霸主', '累计记录100颗星星', 'supernova', 'total', 100),
('恒星守望者', '连续记录7天', 'comet', 'streak', 7),
('星际旅人', '连续记录30天', 'rocket', 'streak', 30),
('喜乐之星', '记录20次喜悦情绪', 'sun', 'specific_joy', 20),
('平和之光', '记录20次平静情绪', 'moon', 'specific_calm', 20),
('希望北极星', '记录20次希望情绪', 'polaris', 'specific_hope', 20),
('情绪大师', '集齐8种不同情绪类型', 'rainbow', 'all_types', 8);
