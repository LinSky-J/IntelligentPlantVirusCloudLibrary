-- ============================================
-- 更新 picture 表，添加诊断相关字段
-- 适用于 MySQL 9.0+ 版本
-- 使用存储过程安全地添加字段（如果不存在）
-- ============================================

USE yu_picture;

-- 创建存储过程来安全添加字段
DELIMITER $$

DROP PROCEDURE IF EXISTS AddColumnIfNotExists$$
CREATE PROCEDURE AddColumnIfNotExists(
    IN tableName VARCHAR(128),
    IN columnName VARCHAR(128),
    IN columnDefinition TEXT
)
BEGIN
    DECLARE columnExists INT DEFAULT 0;
    
    SELECT COUNT(*) INTO columnExists
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = tableName
      AND COLUMN_NAME = columnName;
    
    IF columnExists = 0 THEN
        SET @sql = CONCAT('ALTER TABLE `', tableName, '` ADD COLUMN `', columnName, '` ', columnDefinition);
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
        SELECT CONCAT('字段 ', columnName, ' 添加成功') AS result;
    ELSE
        SELECT CONCAT('字段 ', columnName, ' 已存在，跳过') AS result;
    END IF;
END$$

DELIMITER ;

-- 使用存储过程添加字段
CALL AddColumnIfNotExists('picture', 'is_diagnosis_sample', 'TINYINT DEFAULT 0 NOT NULL COMMENT ''是否为诊断样本: 0-普通图库图片, 1-用户上传用于诊断的图片''');
CALL AddColumnIfNotExists('picture', 'diagnosis_status', 'TINYINT DEFAULT 0 NOT NULL COMMENT ''诊断状态: 0-未诊断, 1-诊断中, 2-诊断完成, 3-诊断失败''');
CALL AddColumnIfNotExists('picture', 'latest_log_id', 'BIGINT NULL COMMENT ''最新一次的诊断日志ID (diagnosis_log表)''');
CALL AddColumnIfNotExists('picture', 'plant_type', 'VARCHAR(64) NULL COMMENT ''植物类型（如：番茄、苹果、玉米等）''');

-- 创建存储过程来安全添加索引
DELIMITER $$

DROP PROCEDURE IF EXISTS AddIndexIfNotExists$$
CREATE PROCEDURE AddIndexIfNotExists(
    IN tableName VARCHAR(128),
    IN indexName VARCHAR(128),
    IN indexDefinition TEXT
)
BEGIN
    DECLARE indexExists INT DEFAULT 0;
    
    SELECT COUNT(*) INTO indexExists
    FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = tableName
      AND INDEX_NAME = indexName;
    
    IF indexExists = 0 THEN
        SET @sql = CONCAT('CREATE INDEX `', indexName, '` ON `', tableName, '` (', indexDefinition, ')');
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
        SELECT CONCAT('索引 ', indexName, ' 创建成功') AS result;
    ELSE
        SELECT CONCAT('索引 ', indexName, ' 已存在，跳过') AS result;
    END IF;
END$$

DELIMITER ;

-- 使用存储过程创建索引
CALL AddIndexIfNotExists('picture', 'idx_is_diagnosis_sample', '`is_diagnosis_sample`');
CALL AddIndexIfNotExists('picture', 'idx_diagnosis_status', '`diagnosis_status`');
CALL AddIndexIfNotExists('picture', 'idx_plant_type', '`plant_type`');
CALL AddIndexIfNotExists('picture', 'idx_latest_log_id', '`latest_log_id`');

-- 清理存储过程（可选）
DROP PROCEDURE IF EXISTS AddColumnIfNotExists;
DROP PROCEDURE IF EXISTS AddIndexIfNotExists;








