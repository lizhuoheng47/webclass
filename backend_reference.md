# 后端详细设计文档 (Backend Detailed Reference)

本文档详细介绍了 MindNexus 后端系统的模块划分、核心类及其主要方法。系统采用 Maven 多模块架构（Modular Monolith）。

## 1. 模块概览

后端工程 (`server`) 分为以下五个子模块：

| 模块名称 | 职责 | 依赖关系 |
| :--- | :--- | :--- |
| **kg-admin** | **启动模块**。包含主程序入口和整体配置。 | 依赖所有其他模块 |
| **kg-core** | **核心业务模块**。包含图谱、节点、笔记本等核心逻辑。 | 依赖 kg-framework |
| **kg-system** | **系统管理模块**。包含用户、权限、认证逻辑。 | 依赖 kg-framework |
| **kg-framework** | **基础设施模块**。包含安全配置、全局异常处理、工具类整合。 | 依赖 kg-common |
| **kg-common** | **公共模块**。包含通用实体、常量、工具类。 | 无 |

---

## 2. 模块详细设计

### 2.1 基础设施模块 (kg-framework)

该模块负责底层的通用能力支持。

#### 核心类：`com.knowledgegraph.framework.util.JwtUtil`
负责 JSON Web Token 的生成与解析，用于无状态认证。

| 方法 | 说明 |
| :--- | :--- |
| `genToken(String username)` | 生成 JWT 令牌。包含 `sub` (用户名) 和 `exp` (过期时间)。有效期 10 小时。 |
| `valiToken(String token, String username)` | 验证令牌是否有效（检查用户名匹配且未过期）。 |
| `exName(String token)` | 从令牌中提取用户名。 |
| `exTime(String token)` | 从令牌中提取过期时间。 |

---

### 2.2 系统管理模块 (kg-system)

负责用户账户体系与安全认证。

#### 控制器：`com.knowledgegraph.system.controller.AuthController`
处理登录、注册与密码找回。

| HTTP 方法 | 路径 | 描述 |
| :--- | :--- | :--- |
| `GET` | `/api/auth/captcha` | **生成验证码**。返回 Base64 图片和 UUID Key，服务端存储验证码。 |
| `POST` | `/api/auth/login` | **用户登录**。验证用户名/密码/验证码，成功后返回 JWT Token。 |
| `POST` | `/api/auth/register` | **用户注册**。创建新用户，成功后自动登录并返回 Token。 |
| `POST` | `/api/auth/forgot-password` | **忘记密码**。验证用户名，生成临时的重置令牌 (Reset Token)。 |
| `POST` | `/api/auth/reset-password` | **重置密码**。验证重置令牌，更新用户密码。 |

#### 实体类：`com.knowledgegraph.system.entity.User`
对应数据库表 `sys_user`。
- 字段: `id`, `username`, `password` (加密), `email`, `createdAt`.

---

### 2.3 核心业务模块 (kg-core)

本模块包含知识图谱的核心逻辑：节点管理、连线管理、笔记本管理与图谱数据渲染。

#### 控制器：`com.knowledgegraph.core.controller.GraphController`
负责提供 ECharts 渲染所需的数据格式。

| HTTP 方法 | 路径 | 描述 |
| :--- | :--- | :--- |
| `GET` | `/api/graph/data` | **获取全局图谱**。当前版本返回所有“笔记本”作为节点，形成星座图。 |
| `GET` | `/api/graph/notebook/{id}` | **获取笔记本内图谱**。返回指定笔记本内的所有**节点 (Nodes)** 和 **连线 (Links)**。包含“结构链” (Structure, 父子关系) 和 “关联链” (Relation, 任意连接)。 |
| `GET` | `/api/graph/node/{id}/recursive-content` | **递归获取内容**。获取该节点及其所有子节点的Markdown内容拼接流。 |

#### 控制器：`com.knowledgegraph.core.controller.NodeController`
知识点的增删改查。

| HTTP 方法 | 路径 | 描述 |
| :--- | :--- | :--- |
| `GET` | `/api/nodes/notebook/{id}` | 获取某笔记本下的所有节点列表。 |
| `GET` | `/api/nodes/{id}` | 获取单个节点详情。 |
| `POST` | `/api/nodes` | **创建节点**。 |
| `PUT` | `/api/nodes/{id}` | **更新节点**。支持更新内容、标题、父节点位置等。 |
| `DELETE` | `/api/nodes/{id}` | **删除节点**。参数 `deleteChildren` (boolean) 控制是级联删除子节点，还是将子节点上移。 |

#### 控制器：`com.knowledgegraph.core.controller.NotebookController`
笔记本（文件夹）的管理。

| HTTP 方法 | 路径 | 描述 |
| :--- | :--- | :--- |
| `GET` | `/api/notebooks` | 获取当前用户的笔记本列表。 |
| `POST` | `/api/notebooks` | 创建新笔记本。 |
| `POST` | `/api/notebooks/import` | **导入 Markdown**。上传 `.md` 文件，解析标题层级自动生成节点树。 |

#### 核心实体

**1. Node (`com.knowledgegraph.core.entity.Node`)**
知识图谱的原子单位。
- `parentId`: 父节点 ID (构建树形结构)。
- `notebookId`: 所属笔记本。
- `weight`: 权重 (影响图谱节点大小)。
- `progress`: 学习进度 (0-100)。

**2. Link (`com.knowledgegraph.core.entity.Link`)**
节点间的任意关联。
- `sourceId` -> `targetId`
- `relationType`: 关系类型 (如 "related", "supports")。

---

### 2.4 启动模块 (kg-admin)

#### 主类：`KnowledgeGraphApplication`
Spring Boot 的启动入口。
- 注解 `@SpringBootApplication`
- 扫描 `com.knowledgegraph.*` 包下的所有组件。

## 3. 关键业务流程

### 3.1 登录流程
1. 前端调用 `GET /captcha` 获取验证码图片。
2. 前端提交 `POST /login` (用户名, 密码, 验证码)。
3. `AuthController` 校验验证码 -> 查询数据库校验密码 -> 调用 `JwtUtil.genToken` 生成 Token。
4. 返回 Token 给前端。

### 3.2 图谱获取流程 (笔记本视图)
1. 前端调用 `GET /api/graph/notebook/{id}`。
2. `GraphController` 查询：
   - 该笔记本下的所有节点 (`nodeMapper.findByNotebookId`)。
   - 该笔记本下的所有连线 (`linkMapper.findByNotebookId`)。
3. **构建节点数据**：将 `Node` 实体转换为 ECharts 节点对象，设置 visualization weight。
4. **构建连线数据**：
   - **结构性连线**: 根据 `node.parentId` 自动生成父子连线。
   - **语义性连线**: 根据 `Link` 表生成任意连线。
5. 返回 JSON 数据 `{ nodes: [], links: [] }`。

### 3.3 节点删除策略
在 `NodeService.deleteNode(Long nodeId, boolean deleteChildren)` 中：
- 如果 `deleteChildren = true`：递归删除所有子孙节点。
- 如果 `deleteChildren = false`：将所有直接子节点的 `parentId` 修改为当前节点的 `parentId` (即子节点“升级”到爷爷节点下)，然后删除当前节点。
