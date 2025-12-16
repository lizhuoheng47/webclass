# 可视化知识图谱系统 - 开发文档

## 1. 项目概述
本系统是一个集成了人工智能辅助功能的**可视化个人知识库平台**。采用图谱（Graph）的方式展示知识点之间的关联，帮助用户构建结构化的知识体系。

- **前端**: Vue 3 + Vite + ECharts
- **后端**: Spring Boot 3.2 + MyBatis
- **数据库**: MySQL 8.0
- **AI**: 集成 OpenAI / LLM 接口

## 2. 环境配置 (Setup)

### 2.1 后端环境 (Server)
- **JDK**: OpenJDK 17 或以上
- **Maven**: 3.8+
- **Database**: MySQL 8.0
    - 创建数据库: `CREATE DATABASE knowledge_graph DEFAULT CHARACTER SET utf8mb4;`
    - 配置文件: `server/src/main/resources/application.properties`

**启动命令**:
```bash
cd server
mvn spring-boot:run
```
服务默认运行在 `http://localhost:8080`。

### 2.2 前端环境 (Client)
- **Node.js**: 18.0 或以上
- **包管理器**: npm 或 yarn

**启动命令**:
```bash
cd client
npm install
npm run dev
```
服务默认运行在 `http://localhost:5173`。

## 3. 项目架构

### 3.1 目录结构
```
root/
├── client/          # Vue 3 前端项目
├── server/          # Spring Boot 后端项目
├── README.md        # 项目说明
└── development_documentation.md # 本开发文档
```

### 3.2 数据库设计
主要包含以下表：
- `nodes`: 存储知识点 (title, content, type, weight, progress)
- `links`: 存储关联关系 (source_id, target_id, relation_type)
- `tags`: 存储标签
- `node_tags`: 节点与标签的多对多关系

## 4. API 接口概览
- `GET /api/nodes`: 获取节点列表
- `GET /api/graph/data`: 获取 ECharts 格式的图谱数据
- `POST /api/ai/ask`: AI 智能问答
- `POST /api/ai/generate`: AI 内容生成

## 5. 功能特性
1.  **可视化展示**: 力导向图、知识树、标签云。
2.  **知识管理**: Markdown 编辑、双向链接管理。
3.  **AI 实验室**: 结合上下文的智能问答、自动生成笔记。
4.  **仪表盘**: 统计数据与学习进度追踪。
