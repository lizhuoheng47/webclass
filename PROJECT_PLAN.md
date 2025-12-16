# 可视化知识图谱系统 - 深度项目规划书 (Project Plan)

> **版本 (Version)**: 2.0
> **最后更新**: 2025-12-16

---

## 1. 核心技术栈详解 (Technology Stack)

本项目采用前后端分离架构，旨在通过现代化的技术栈提供高性能、易扩展的开发体验。

### 1.1 前端架构 (Frontend)
- **框架核心**: **Vue 3 (Composition API)** - 利用 `setup` 语法糖和组合式 API 提供更好的逻辑复用和代码组织能力，特别适合处理图谱交互这种复杂逻辑。
- **构建工具**: **Vite 5+** - 提供极速的冷启动和 HMR (热更新) 体验。
- **可视化引擎**: **Apache ECharts 5** - 专注于力导向图 (Graph) 的渲染，支持 Canvas 模式，性能优异且交互丰富。
- **状态管理**: **Vue Reactive/Ref** - 本项目规模适中，直接使用 Vue 3 响应式系统即可，使用 Pinia。
- **网络请求**: **Axios** - 封装统一的拦截器，处理 API 响应和错误提示。
- **UI 样式**: 原生 **CSS3 Variables** + Scoped CSS - 保证组件样式隔离，同时利用 CSS 变量实现主题切换（如深色模式）。

### 1.2 后端架构 (Backend)
- **核心框架**: **Spring Boot 3.2.0** - 基于 Java 17，提供自动配置和内嵌 Tomcat 容器。
- **ORM 框架**: **MyBatis** - 混合持久层架构。MyBatis 负责复杂的动态 SQL 和报表查询。
- **工具库**: **Lombok** - 消除 Java 样板代码 (Getter/Setter/Builder)。
- **AI 集成**: **Spring RestTemplate** - 用于对接 OpenAI / Azure OpenAI / Local LLM (如 Ollama) 接口。

### 1.3 数据库 (Database)
- **MySQL 8.0** - 关系型数据库，存储节点的基础信息。
- *未来扩展考虑*: 当为了进行深度的图算法分析（如查找六度人脉）或数据量达到百万级时，可考虑引入 Neo4j 作为专用图数据库。

---

## 2. 数据库详细设计 (Detailed Database Schema)

### 2.1 实体关系图 (ER 概述)
- **Node (1) --- (*) Link**: 一个节点可以是多条关系的源头或目标。
- **Node (*) --- (*) Tag**: 一个节点可以拥有多个标签，一个标签可以标记多个节点 (Many-to-Many)。

### 2.2 表结构定义

#### 2.2.1 知识节点表 (`nodes`)
存储核心知识单元。

| 字段名 | 类型 | 说明 | 约束 |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | 主键 ID | Auto Increment |
| `title` | VARCHAR(255) | 节点标题 | Not Null |
| `content` | TEXT | 节点详情内容 | 支持 Markdown 格式 |
| `type` | VARCHAR(50) | 节点类型 | 如 Concept, Person, Event |
| `weight` | INT | 权重/重要性 | 0-100, 影响图谱节点大小 |
| `progress` | INT | 学习进度 | 0-100, 可视化为进度环 |
| `created_at` | DATETIME | 创建时间 | 自动生成 |
| `updated_at` | DATETIME | 更新时间 | 自动生成 |

#### 2.2.2 关系链接表 (`links`)
存储节点之间的有向边。

| 字段名 | 类型 | 说明 | 约束 |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | 主键 ID | Auto Increment |
| `source_id` | BIGINT | 源节点 ID | FK -> nodes.id |
| `target_id` | BIGINT | 目标节点 ID | FK -> nodes.id |
| `relation_type` | VARCHAR(50) | 关系类型 | 如 "包含", "依赖", "相关" |
| `created_at` | DATETIME | 创建时间 | 自动生成 |

> **唯一约束**: `UniqueConstraint(source_id, target_id)` 避免重复建立相同的边。

#### 2.2.3 标签表 (`tags`)
| 字段名 | 类型 | 说明 | 约束 |
| :--- | :--- | :--- | :--- |
| `id` | BIGINT | 主键 ID | Auto Increment |
| `name` | VARCHAR(50) | 标签名称 | Unique, Not Null |

#### 2.2.4 节点-标签关联表 (`node_tags`)
| 字段名 | 类型 | 说明 |
| :--- | :--- | :--- |
| `node_id` | BIGINT | 节点 ID |
| `tag_id` | BIGINT | 标签 ID |

---

## 3. 页面与功能规划 (Page Planning)

### 3.1 仪表盘首页 (Dashboard)
- **布局**: Grid 布局，展示核心指标卡片。
- **功能**:
    - **统计卡片**: 知识点总数、连接总数、今日新增。
    - **最近活动**: 列出最近修改或创建的 5 个节点。
    - **学习进度概览**: 饼图或进度条展示已掌握 vs 未掌握的节点比例。

### 3.2 全局图谱视图 (Graph View - Core)
这是系统的核心界面。
- **主画布**: 全屏展示力导向图。
    - **交互**: 滚轮缩放、拖拽平移、点击节点高亮、悬停显示摘要。
    - **右键菜单**: 在节点上右键呼出菜单 -> "编辑", "删除", "Ask AI", "以此为中心展开"。
- **控制栏 (浮动)**:
    - 筛选器：根据 Tag 或 Type 过滤显示的节点。
    - 布局参数：调整引力大小、连线长度（解决节点过于密集的问题）。
    - 模式切换：2D/3D (若升级 ECharts GL) 或 树状/网状 切换。

### 3.3 节点编辑器 (Node Editor / Drawer)
点击节点后从右侧滑出的抽屉组件。
- **双模式**:
    - **阅读模式**: 渲染好的 Markdown 内容，美观易读。
    - **编辑模式**: 左侧输入源码，右侧实时预览 (Split View)。
- **元数据管理**: 下拉选择 Tag，滑块调整 Weight 和 Progress。
- **AI 辅助区**: "润色文本"、"扩充内容" 按钮集成在工具栏中。

### 3.4 智能问答侧边栏 (AI Copilot)
一个常驻或可折叠的聊天窗口。
- **Context-Aware**: 当用户在图谱中选中 "Java" 节点时，AI 的 System Prompt 会自动注入 "User is currently looking at Java node..."，从而回答更精准。
- **功能**:
    - 自由对话。
    - "解释这个概念"。
    - "生成相关考题"。

---

## 4. 改进与演进方案 (Improvements & Roadmap)

### 4.1 性能优化 (Performance)
当前架构在节点数 < 1000 时表现良好，但随着知识库膨胀，需要考虑：
1.  **前端渲染优化**:
    - 引入 **WebGL** (通过 ECharts GL 或 D3 + PIXI.js) 来渲染上万个节点。
    - 实现 **LOD (Level of Detail)**: 缩小时只显示大节点，放大时才显示细节和标签。
2.  **后端查询优化**:
    - **分页与懒加载**: 初始只加载根节点或高权重节点，点击节点后再动态 `fetch` 其邻居节点。
    - **Redis 缓存**: 对常用的图谱结构数据 (`/api/graph/data`) 进行缓存，减少数据库 join 查询。

### 4.2 智能化升级 (AI Evolution) - *RAG 架构*
目前 AI 仅能看到当前选中的节点内容。为了实现"全局知识问答"：
1.  **引入向量数据库 (Vector Database)**: 如 Milvus 或 pgvector。
2.  **Embedding 流程**: 用户保存节点时，将 Content 调用 Embedding API 转为向量存入库。
3.  **RAG (检索增强生成)**:
    - 用户问 "我记录的知识里关于多线程的有哪些？"
    - 系统先在向量库搜索语义相关的 Top-K 片段。
    - 将这些片段组装给 LLM，生成综述性回答。
    - **改进点**: 这将使个人的知识库真正变成一个"可对话的第二大脑"。

### 4.3 协作与交互 (Collaboration & UX)
1.  **实时协作**:
    - 引入 **WebSocket**，允许多人同时编辑同一个图谱，并在画布上实时看到其他人的鼠标位置。
2.  **版本控制 (History)**:
    - 为 `content` 字段增加版本历史表 (`node_history`)，支持回滚到之前的笔记版本。
3.  **多模态支持**:
    - 支持直接粘贴图片上传（目前仅支持文本）。
    - 每一个节点允许关联 PDF 或 网页链接，并能在应用内预览。

### 4.4 部署与运维
1.  **Docker 化**: 提供 `docker-compose.yml` 一键拉起 Server + Client + MySQL。
2.  **自动化备份**: 每日定时 dump sql 到指定目录，防止数据丢失。

## 5. 总结
本项目不仅仅是一个笔记工具，更是一个**知识操作系统**。通过图数据库的理念管理个人知识，配合 AI 的生成与检索能力，能够极大地提升知识的内化效率。接下来的重点应放在 **RAG 架构的引入** 和 **大规模节点渲染性能** 的优化上。
