# 高级知识图谱系统 - 全功能运行指南 (v4.1)

## 1. 新增功能特性 (Phase 4.1 Update)
- **➕ 手动添加节点**: 在图谱空间工具栏新增了 "添加" 按钮，允许用户直接在界面上创建新的知识节点，支持输入标题和 Markdown 内容。

## 2. 启动步骤 (Start Up)

### 后端 (Backend)
1. 确保 MySQL 数据库 `knowledge_graph` 存在。
2. 启动后端：
   ```bash
   cd f:\webclass\server
   mvn spring-boot:run
   ```

### 前端 (Frontend)
1. 启动前端：
   ```bash
   cd f:\webclass\client
   npm run dev
   ```
2. 浏览器访问：`http://localhost:5173`

## 3. 功能操作指引 (New)

### 3.1 知识图谱 - 添加节点
1. 进入侧边栏 **"知识图谱"**。
2. 点击工具栏左侧的 **"➕ 添加"** 按钮。
3. 在弹出的窗口中输入：
    - **标题**: 节点的显示的名称。
    - **内容**: 节点的详细描述（支持 Markdown）。
4. 点击 "创建"，图谱会自动刷新并显示新节点。

### 3.2 视觉体验
- 全局浅色液态玻璃主题。
- 个人中心支持自定义头像上传。
- 登录页支持密码找回（模拟）。

## Troubleshooting
- 如果添加节点后图谱未刷新，请尝试手动刷新页面或检查控制台是否有网络错误。
- *头像上传*前请确认已运行 SQL: `ALTER TABLE users ADD COLUMN avatar TEXT;`
