# 可视化知识图谱系统 - 开发文档

## 1. 环境配置 (Setup)

### 1.1 后端环境 (Server)
- **JDK**: OpenJDK 17 或以上
- **Maven**: 3.8+
- **Database**: MySQL 8.0
    - 创建数据库: `CREATE DATABASE knowledge_graph DEFAULT CHARACTER SET utf8mb4;`
    - 修改配置: `server/src/main/resources/application.properties` 中的 `spring.datasource.url/username/password`。

**启动命令**:
```bash
cd server
mvn spring-boot:run
```
服务默认运行在 `http://localhost:8080`。

### 1.2 前端环境 (Client)
- **Node.js**: 18.0 或以上
- **Package Manager**: npm 或 yarn

**启动命令**:
```bash
cd client
npm install
npm run dev
```
服务默认运行在 `http://localhost:5173`。

## 2. 项目架构 (Architecture)

### 2.1 后端目录结构
```
server/src/main/java/com/knowledgegraph/server/
├── config/          # 全局配置 (Cors, AIConfig)
├── controller/      # API 控制层 (处理 HTTP 请求)
├── service/         # 业务逻辑层 (复杂逻辑, AI 调用)
├── repository/      # 数据访问层 (JPA Interface)
├── entity/          # 数据库实体 (Node, Link, Tag)
└── dto/             # 数据传输对象
```

### 2.2 前端目录结构
```
client/src/
├── api/             # Axios 请求封装
├── components/      # Vue 组件
│   ├── GraphView.vue    # 核心图谱组件 (ECharts)
│   ├── NodeEditor.vue   # 节点编辑器
│   └── AIChatPanel.vue  # AI 聊天面板
├── views/           # 页面级组件 (如有)
└── App.vue          # 根组件
```

## 3. 核心 API 说明

### 3.1 节点管理 (Node API)
- `GET /api/nodes`: 获取所有节点
- `GET /api/nodes/{id}`: 获取指定节点详情
- `POST /api/nodes`: 创建新节点
- `PUT /api/nodes/{id}`: 更新节点
- `DELETE /api/nodes/{id}`: 删除节点

### 3.2 图谱数据 (Graph API)
- `GET /api/graph/data`: 获取完整的图谱数据（包含 `nodes` 和 `links` 数组），格式经过优化可直接供 ECharts 使用。

### 3.3 AI 服务 (AI API)
- `POST /api/ai/ask`: 向 AI 提问
    - Request: `{ "question": "...", "context": "NodeTitle", "content": "NodeContent" }`
    - Response: `{ "answer": "..." }`
- `POST /api/ai/generate`: 生成节点内容
    - Request: `{ "title": "Javascript" }`
    - Response: `{ "content": "..." }`

## 4. 常见问题 (FAQ)

**Q: 启动时报错 'Connection refused'**
A: 请检查 MySQL 服务是否启动，以及 `application.properties` 中的数据库连接信息是否正确。

**Q: AI 回复一直是模拟数据**
A: 请检查后端配置是否填入了有效的 `openai.api-key`。如果没有 Key，系统会自动通过 `AIService` 的 `generateMockAnswer` 方法返回模拟数据，不影响系统运行。
