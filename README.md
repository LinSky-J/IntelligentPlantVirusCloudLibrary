# 智能植物云图库项目理解文档

## 项目概述

这是一个基于 Spring Boot + Vue 3 的全栈智能植物云图库系统，名为 "智能植物云图库"。该项目专注于植物图片管理和 AI 辅助植物疾病诊断功能，支持多用户协作、图片分类管理、空间隔离等功能。

<img width="940" height="476" alt="image" src="https://github.com/user-attachments/assets/b1d1f938-2ce2-4c4a-b83b-78546a0dd37a" />


<img width="940" height="522" alt="image" src="https://github.com/user-attachments/assets/bca97190-6ad9-4f3c-8869-212843bf28da" />


<img width="936" height="469" alt="image" src="https://github.com/user-attachments/assets/e08626eb-d6d2-441c-a85e-24bca0234120" />
## 技术架构

<img width="894" height="535" alt="image" src="https://github.com/user-attachments/assets/73bb3738-d704-4c4f-8902-bb1865603863" />


<img width="898" height="588" alt="image" src="https://github.com/user-attachments/assets/8edfdfdd-2e27-437a-8d3f-e9a9b571ea97" />


### 模型训练结果

<img width="1200" height="1200" alt="results" src="https://github.com/user-attachments/assets/3ded52c5-1316-43ec-a611-b69061ddefda" />


<img width="3000" height="2250" alt="confusion_matrix" src="https://github.com/user-attachments/assets/44d10008-1348-4764-b568-b1cf676430e4" />


<img width="3000" height="2250" alt="confusion_matrix_normalized" src="https://github.com/user-attachments/assets/84eb4787-2923-4b75-a528-11f6ad1df0a9" />


### 后端技术栈

- 框架: Spring Boot 2.7.6
- 数据库: MySQL + MyBatis-Plus
- 缓存: Redis + Caffeine
- 权限认证: Sa-Token
- 分库分表: Apache ShardingSphere
- 对象存储：腾讯云 COS
- 工具库: Hutool、Lombok
- 接口文档: Knife4j

### 前端技术栈

- 框架: Vue 3 + TypeScript
- UI 组件库: Ant Design Vue
- 状态管理: Pinia
- 路由: Vue Router
- HTTP 客户端: Axios
- 图表库: ECharts + echarts-wordcloud
- 构建工具: Vite

## 项目结构

plaintext

```
yu-picture
├── yu-picture-backend/          # 后端项目
│   ├── src/main/java/com/yupi/yupicturebackend/
│   │   ├── controller/          # 控制层
│   │   ├── model/               # 数据模型
│   │   │   └── entity/          # 实体类
│   │   ├── service/             # 业务逻辑层
│   │   ├── mapper/              # 数据访问层
│   │   ├── common/              # 通用类
│   │   └── manager/             # 管理器
│   └── src/main/resources/
│       └── application.yml      # 配置文件
└── yu-picture-frontend/         # 前端项目
    ├── src/
    │   ├── components/          # 组件
    │   ├── pages/               # 页面
    │   ├── router/              # 路由
    │   ├── stores/              # 状态管理
    │   ├── api/                 # API接口
    │   └── assets/              # 静态资源
    └── package.json             # 依赖配置
```

## 核心功能模块

1. **用户管理模块**
   - 用户注册与登录
   - 用户角色管理（普通用户 / 管理员）
   - 会员系统（VIP 过期时间、兑换码等）
2. **空间管理模块**
   - 支持私有空间和团队空间
   - 空间级别：普通版 / 专业版 / 旗舰版
   - 空间容量限制（最大大小、最大数量）
   - 空间成员管理（浏览者 / 编辑者 / 管理员）
3. **图片管理模块**
   - 图片上传、分类、标签管理
   - 图片元数据提取（尺寸、格式、颜色、比例等）
   - 图片审核机制（待审核 / 通过 / 拒绝）
   - 基于空间的分表存储（使用 ShardingSphere）
4. **植物诊断模块**
   - 植物叶片病毒识别功能
   - 诊断状态管理（未诊断 / 诊断中 / 诊断完成 / 诊断失败）
   - 诊断日志记录
5. **权限控制模块**
   - 基于 Sa-Token 的会话管理
   - 基于空间的角色权限控制
   - API 接口权限验证

## 数据库设计

### 主要实体表

- User 表：用户信息（账号、密码、昵称、角色等）
- Space 表：空间信息（名称、级别、类型、容量等）
- Picture 表：图片信息（URL、名称、分类、标签、尺寸等）
- SpaceUser 表：空间用户关系（用户在空间中的角色）
- AiModel 表: AI 模型信息
- DiagnosisLog 表：诊断日志

### 分表策略

- Picture 表采用基于 spaceId 的动态分表策略
- 使用自定义的 PictureShardingAlgorithm 实现分表逻辑

## 前端页面结构

### 主要页面

- 首页：公共图库展示
- 用户相关：登录、注册、会员兑换
- 图片管理：上传、批量上传、详情、搜索
- 空间管理：创建、详情、成员管理、分析
- 植物诊断：叶片病毒识别功能
- 后台管理：用户管理、图片管理、空间管理

### 布局结构

- GlobalHeader: 全局头部，包含 Logo、导航菜单、用户信息
- GlobalSider: 全局侧边栏，显示个人空间和团队空间
- BasicLayout: 基础布局，整合头部、侧边栏和内容区

## 特色功能

1. **智能分表**

   - 基于 Apache ShardingSphere 实现图片表的动态分表
   - 根据 spaceId 将图片数据分散到不同物理表中

2. **植物诊断**

   - 专门的植物叶片病毒识别功能
   - 支持诊断状态跟踪和日志记录

   

3. **空间隔离**

   - 支持私有空间和团队空间
   - 不同空间的图片数据完全隔离

4. **会员系统**

   - VIP 会员机制，支持过期时间和兑换码
   - 不同级别的空间容量限制

5. **图片处理**

   - 自动提取图片元数据（尺寸、格式、颜色等）
   - 支持缩略图生成

## 部署配置

### 后端配置

- 端口: 8123
- 上下文路径: /api
- 数据库: MySQL
- 缓存: Redis
- 文件上传大小限制: 10MB

### 前端配置

- 开发服务器代理配置（可选）
- API 基础 URL 配置
- 环境区分（开发 / 生产）

## 总结

这是一个功能完善的智能植物云图库系统，具有良好的架构设计和丰富的功能特性。项目采用了现代化的技术栈，实现了用户管理、空间管理、图片管理、植物诊断等核心功能，特别适合用于植物相关的图片管理和 AI 辅助诊断场景。项目还具备良好的扩展性，通过分表策略支持大规模数据存储，通过权限控制实现多用户协作。
