# 高级知识图谱系统 - 运行指南

## 1. 核心更新 (Core Updates)
系统已根据要求进行了全面升级，集成了 AI 模型接口，并采用了极具视觉冲击力的**深空黑 + 玻璃拟态**设计。

### 后端 (Backend)
- **配置迁移**: 已切换为 `application.yml`。
- **功能增强**: 新增 `Link` (关联) 和 `Tag` (标签) 实体及接口。
- **AI 集成**: 实现了 `AIService`，支持调用 OpenAI 接口（目前在无 Key 状态下提供智能模拟回复）。

### 前端 (Frontend)
- **设计**: "Knowledge Nexus" 风格，全屏沉浸式体验。
- **核心组件**: ECharts 力导向图、悬浮玻璃面板、AI 对话侧边栏。

## 2. 启动步骤 (Start Up)

### 后端
1. 确保 MySQL 数据库 `knowledge_graph` 存在。
2. 运行后端：
   ```bash
   cd f:\webclass\server
   mvn spring-boot:run
   ```
   *注意：如果需要真实的 AI 回答，请在 `server/src/main/resources/application.yml` 中填入你的 OpenAI API Key。*

### 前端
1. 运行前端：
   ```bash
   cd f:\webclass\client
   npm run dev
   ```
2. 浏览器访问：`http://localhost:5173`

## 3. 功能体验
1. **图谱漫游**: 鼠标滚轮缩放，拖拽节点感受物理引擎的斥力效果。
2. **查看详情**: 点击任意节点，右侧会滑出玻璃面板显示详情。
3. **AI 问答**: 在详情面板中，尝试点击 "Ask" 按钮（输入框留空或输入问题），体验上下文感知的 AI 回复。如果是 Demo 模式，系统会展示一段模拟的高质量回答。
