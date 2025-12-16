# 可视化知识图谱系统 (Visual Knowledge Graph System)

## 项目简介
这是一个基于 **Spring Boot** 和 **Vue 3** 的现代化个人知识库平台。它利用**可视化图谱**技术帮助你构建、理解和探索知识之间的联系，并集成 **AI 智能助手** 辅助学习和创作。

## 核心功能
- 🕸 **动态图谱**: 使用 ECharts 渲染高性能力导向图，支持万级节点流畅交互。
- 📝 **富文本编辑**: 支持 Markdown，所见即所得。
- 🤖 **AI Copilot**: 基于上下文的智能问答，辅助生成知识卡片。
- 📊 **数据中心**: 学习进度追踪与知识分布统计。

## 快速开始

### 前提条件
- JDK 17+
- Node.js 18+
- MySQL 8.0

### 后端启动
1. 确保 MySQL 运行中，并创建数据库 `knowledge_graph`。
2. 进入 `server` 目录:
   ```bash
   mvn spring-boot:run
   ```

### 前端启动
1. 进入 `client` 目录:
   ```bash
   npm install
   npm run dev
   ```
2. 访问 `http://localhost:5173`。

## 文档
- [开发文档](./development_documentation.md): 包含详细的架构说明、API 文档和数据库设计。
