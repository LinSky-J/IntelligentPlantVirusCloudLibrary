-- 创建库
create database if not exists yu_picture;

-- 切换库
use yu_picture;

-- 用户表
create table if not exists user
(
    id           bigint auto_increment comment 'id' primary key,
    userAccount  varchar(256)                           not null comment '账号',
    userPassword varchar(512)                           not null comment '密码',
    userName     varchar(256)                           null comment '用户昵称',
    userAvatar   varchar(1024)                          null comment '用户头像',
    userProfile  varchar(512)                           null comment '用户简介',
    userRole     varchar(256) default 'user'            not null comment '用户角色：user/admin',
    editTime     datetime     default CURRENT_TIMESTAMP not null comment '编辑时间',
    createTime   datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime   datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete     tinyint      default 0                 not null comment '是否删除',
    UNIQUE KEY uk_userAccount (userAccount),
    INDEX idx_userName (userName)
) comment '用户' collate = utf8mb4_unicode_ci;

-- 图片表
create table if not exists picture
(
    id           bigint auto_increment comment 'id' primary key,
    url          varchar(512)                       not null comment '图片 url',
    name         varchar(128)                       not null comment '图片名称',
    introduction varchar(512)                       null comment '简介',
    category     varchar(64)                        null comment '分类',
    tags         varchar(512)                       null comment '标签（JSON 数组）',
    picSize      bigint                             null comment '图片体积',
    picWidth     int                                null comment '图片宽度',
    picHeight    int                                null comment '图片高度',
    picScale     double                             null comment '图片宽高比例',
    picFormat    varchar(32)                        null comment '图片格式',
    userId       bigint                             not null comment '创建用户 id',
    createTime   datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    editTime     datetime default CURRENT_TIMESTAMP not null comment '编辑时间',
    updateTime   datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete     tinyint  default 0                 not null comment '是否删除',
    INDEX idx_name (name),                 -- 提升基于图片名称的查询性能
    INDEX idx_introduction (introduction), -- 用于模糊搜索图片简介
    INDEX idx_category (category),         -- 提升基于分类的查询性能
    INDEX idx_tags (tags),                 -- 提升基于标签的查询性能
    INDEX idx_userId (userId)              -- 提升基于用户 ID 的查询性能
) comment '图片' collate = utf8mb4_unicode_ci;


ALTER TABLE picture
    -- 添加新列
    ADD COLUMN reviewStatus INT DEFAULT 0 NOT NULL COMMENT '审核状态：0-待审核; 1-通过; 2-拒绝',
    ADD COLUMN reviewMessage VARCHAR(512) NULL COMMENT '审核信息',
    ADD COLUMN reviewerId BIGINT NULL COMMENT '审核人 ID',
    ADD COLUMN reviewTime DATETIME NULL COMMENT '审核时间';

-- 创建基于 reviewStatus 列的索引
CREATE INDEX idx_reviewStatus ON picture (reviewStatus);

ALTER TABLE picture
    -- 添加新列
    ADD COLUMN thumbnailUrl varchar(512) NULL COMMENT '缩略图 url';


-- 空间表
create table if not exists space
(
    id         bigint auto_increment comment 'id' primary key,
    spaceName  varchar(128)                       null comment '空间名称',
    spaceLevel int      default 0                 null comment '空间级别：0-普通版 1-专业版 2-旗舰版',
    maxSize    bigint   default 0                 null comment '空间图片的最大总大小',
    maxCount   bigint   default 0                 null comment '空间图片的最大数量',
    totalSize  bigint   default 0                 null comment '当前空间下图片的总大小',
    totalCount bigint   default 0                 null comment '当前空间下的图片数量',
    userId     bigint                             not null comment '创建用户 id',
    createTime datetime default CURRENT_TIMESTAMP not null comment '创建时间',
    editTime   datetime default CURRENT_TIMESTAMP not null comment '编辑时间',
    updateTime datetime default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete   tinyint  default 0                 not null comment '是否删除',
    -- 索引设计
    index idx_userId (userId),        -- 提升基于用户的查询效率
    index idx_spaceName (spaceName),  -- 提升基于空间名称的查询效率
    index idx_spaceLevel (spaceLevel) -- 提升按空间级别查询的效率
) comment '空间' collate = utf8mb4_unicode_ci;

-- 添加新列
ALTER TABLE picture
    ADD COLUMN spaceId bigint  null comment '空间 id（为空表示公共空间）';

-- 创建索引
CREATE INDEX idx_spaceId ON picture (spaceId);

-- 添加新列
ALTER TABLE picture
    ADD COLUMN picColor varchar(16) null comment '图片主色调';

-- 支持空间类型，添加新列
ALTER TABLE space
    ADD COLUMN spaceType int default 0 not null comment '空间类型：0-私有 1-团队';

CREATE INDEX idx_spaceType ON space (spaceType);

-- 空间成员表
create table if not exists space_user
(
    id         bigint auto_increment comment 'id' primary key,
    spaceId    bigint                                 not null comment '空间 id',
    userId     bigint                                 not null comment '用户 id',
    spaceRole  varchar(128) default 'viewer'          null comment '空间角色：viewer/editor/admin',
    createTime datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    -- 索引设计
    UNIQUE KEY uk_spaceId_userId (spaceId, userId), -- 唯一索引，用户在一个空间中只能有一个角色
    INDEX idx_spaceId (spaceId),                    -- 提升按空间查询的性能
    INDEX idx_userId (userId)                       -- 提升按用户查询的性能
) comment '空间用户关联' collate = utf8mb4_unicode_ci;

-- 扩展用户表：新增会员功能
ALTER TABLE user
    ADD COLUMN vipExpireTime datetime NULL COMMENT '会员过期时间',
    ADD COLUMN vipCode varchar(128) NULL COMMENT '会员兑换码',
    ADD COLUMN vipNumber bigint NULL COMMENT '会员编号';


-- AI模型管理表
CREATE TABLE IF NOT EXISTS `ai_model` (
    `id`           BIGINT AUTO_INCREMENT COMMENT '主键ID' PRIMARY KEY,
    `model_name`   VARCHAR(255) NOT NULL COMMENT '模型名称 (如: 植物病害通用模型v1.2)',
    `model_version` VARCHAR(50)  NOT NULL COMMENT '模型版本号',
    `model_type`   VARCHAR(50)  DEFAULT 'classification' NOT NULL COMMENT '模型类型: classification, detection',
    `model_path`   VARCHAR(512) NOT NULL COMMENT '模型权重文件路径 (.pt 或 .onnx)',
    `class_count`  INT          NOT NULL COMMENT '支持的类别数量 (如: 38)',
    `class_labels` TEXT         COMMENT '类别标签列表 (JSON数组, e.g., ["Apple___Black_rot", "Tomato___healthy"])',
    `description`  TEXT         NULL COMMENT '模型简介',
    `status`       TINYINT      DEFAULT 1 NOT NULL COMMENT '状态: 0-禁用, 1-启用',
    `is_default`   TINYINT      DEFAULT 0 NOT NULL COMMENT '是否为默认模型: 0-否, 1-是',
    
    -- 标准审计字段
    `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '创建时间',
    `update_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_delete`    TINYINT      DEFAULT 0 NOT NULL COMMENT '是否删除',
    
    UNIQUE KEY `uk_model_version` (`model_version`)
) COMMENT 'AI模型管理表' COLLATE = utf8mb4_unicode_ci;

-- 诊断日志表
CREATE TABLE IF NOT EXISTS `diagnosis_log` (
    `id`              BIGINT AUTO_INCREMENT COMMENT '主键ID' PRIMARY KEY,
    `picture_id`      BIGINT       NOT NULL COMMENT '关联的图片ID (picture表)',
    `user_id`         BIGINT       NOT NULL COMMENT '发起诊断的用户ID',
    `model_id`        BIGINT       NOT NULL COMMENT '使用的AI模型ID (ai_model表)',
    
    `result_label`    VARCHAR(255) NOT NULL COMMENT '识别出的原始标签 (如: Tomato___Early_blight)',
    `confidence`      DECIMAL(5, 4) NOT NULL COMMENT '置信度 (0.0000 - 1.0000)',
    `raw_response`    TEXT         NULL COMMENT 'AI服务返回的原始JSON',
    `processing_time` INT          NULL COMMENT '处理耗时(毫秒)',
    
    `user_feedback`   TINYINT      NULL COMMENT '用户反馈: 0-不准, 1-准确',
    
    -- 标准审计字段
    `create_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL COMMENT '诊断时间',
    `update_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_delete`       TINYINT      DEFAULT 0 NOT NULL COMMENT '是否删除',

    -- 索引
    INDEX `idx_picture_id` (`picture_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_model_id` (`model_id`)
) COMMENT 'AI诊断日志表' COLLATE = utf8mb4_unicode_ci;

-- 修改 picture 表
ALTER TABLE `picture`
    ADD COLUMN `is_diagnosis_sample` TINYINT DEFAULT 0 NOT NULL COMMENT '是否为诊断样本: 0-普通图库图片, 1-用户上传用于诊断的图片',
    ADD COLUMN `diagnosis_status` TINYINT DEFAULT 0 NOT NULL COMMENT '诊断状态: 0-未诊断, 1-诊断中, 2-诊断完成, 3-诊断失败',
    ADD COLUMN `latest_log_id` BIGINT NULL COMMENT '最新一次的诊断日志ID (diagnosis_log表)';

-- 为新字段创建索引
CREATE INDEX `idx_is_diagnosis_sample` ON `picture` (`is_diagnosis_sample`);