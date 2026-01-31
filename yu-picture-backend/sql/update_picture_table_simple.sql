-- ============================================
-- 更新 picture 表，添加诊断相关字段（简单版本）
-- 适用于 MySQL 9.0+ 版本
-- 直接执行，如果字段已存在会报错，可以忽略
-- ============================================

USE yu_picture;

-- 添加诊断相关字段
ALTER TABLE `picture`
    ADD COLUMN `is_diagnosis_sample` TINYINT DEFAULT 0 NOT NULL COMMENT '是否为诊断样本: 0-普通图库图片, 1-用户上传用于诊断的图片',
    ADD COLUMN `diagnosis_status` TINYINT DEFAULT 0 NOT NULL COMMENT '诊断状态: 0-未诊断, 1-诊断中, 2-诊断完成, 3-诊断失败',
    ADD COLUMN `latest_log_id` BIGINT NULL COMMENT '最新一次的诊断日志ID (diagnosis_log表)',
    ADD COLUMN `plant_type` VARCHAR(64) NULL COMMENT '植物类型（如：番茄、苹果、玉米等）';

-- 创建索引
CREATE INDEX `idx_is_diagnosis_sample` ON `picture` (`is_diagnosis_sample`);
CREATE INDEX `idx_diagnosis_status` ON `picture` (`diagnosis_status`);
CREATE INDEX `idx_plant_type` ON `picture` (`plant_type`);
CREATE INDEX `idx_latest_log_id` ON `picture` (`latest_log_id`);








