# 可视化知识图谱系统 - 开发文档

## 1. 项目概述
本系统是一个集成了人工智能辅助功能的**可视化个人知识库平台**。采用图谱（Graph）的方式展示知识点之间的关联，帮助用户构建结构化的知识体系。

### 技术架构
- **前端**: Vue 3 + Vite + ECharts
- **后端**: Spring Boot 3.2 (多模块) + MyBatis-Plus
- **数据库**: MySQL 8.0
- **鉴权**: JWT (JSON Web Token)

## 2. 环境配置 (Setup)

### 2.1 后端环境 (Server)
- **JDK**: OpenJDK 17 或以上
- **Maven**: 3.8+
- **Database**: MySQL 8.0
    - 创建数据库: `CREATE DATABASE knowledge_graph DEFAULT CHARACTER SET utf8mb4;`
    - 主配置文件位于 `server/kg-admin/src/main/resources`

**启动建议**:
推荐使用 IDEA 打开 `server/pom.xml` 作为父工程，然后运行 `kg-admin` 模块的主程序 `KnowledgeGraphApplication`。

### 2.2 前端环境 (Client)
- **Node.js**: 18.0 或以上
- **包管理器**: npm 或 yarn

**启动命令**:
```bash
cd client
npm install
npm run dev
```

## 3. 项目架构详解

### 3.1 后端模块设计
后端采用 Maven 多模块架构，解耦清晰：

*   **kg-admin**: 启动模块，包含主启动类和配置文件，聚合其他模块。
*   **kg-core**: 核心业务模块，包含图谱服务、节点管理、路径搜索等逻辑。
*   **kg-system**: 系统管理模块，包含用户 (`User`)、认证 (`Auth`) 等功能。
*   **kg-framework**: 框架基础设施，包含全局异常处理、MyBatis 配置、安全配置等。
*   **kg-common**: 通用工具模块，包含工具类 (`Hutool` 封装)、通用实体 (`Result`, `BaseEntity`)。

### 3.2 数据库设计
主要包含以下表：
- `sys_user`: 用户表
- `kg_nodes`: 知识点表 (id, title, content, type...)
- `kg_links`: 关联关系表 (source_id, target_id)
- `kg_tags`: 标签表
- `kg_notebooks`: 笔记本/目录表

## 4. API 接口概览
接口主要分布在 `kg-system` (用户相关) 和 `kg-core` (业务相关) 的 Controller 中。

- **Auth**: `/api/auth/login`, `/api/auth/register` (位于 `kg-system`)
- **Node**: `/api/nodes` (CRUD)
- **Graph**: `/api/graph` (获取图谱数据)

## 5. 前端架构
前端位于 `client` 目录，基于 Vue 3 + Vite。
- `views/GraphSpace.vue`: 核心图谱展示页面，集成 ECharts。
- `views/Notebooks.vue`: 知识列表管理。
- `api/`: 封装 Axios 请求。
