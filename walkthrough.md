# 高级知识图谱系统 - 全功能运行指南

## 1. 新增功能特性 (Phase 2 Update)
系统已完成深度升级，包含以下亮点：
- **🔐 安全认证**: JWT + 图形验证码登录/注册。
- **🚀 极速性能**: 后端集成 Caffeine 缓存，微秒级数据读取。
- **🧪 知识实验**:
    - **寻路算法 (Pathfinding)**: 自动计算两点间的最短关联路径。
    - **时空回放 (Time Travel)**: 拖动滑块，重演知识库的演化历史。
- **📂 数据便携**: 支持 Markdown 文件的批量导入与 zip 导出。
- **✨ 门户首页**: 炫酷的 "Knowledge Nexus" 启动页。

## 2. 启动步骤 (Start Up)

### 后端 (Backend)
1. 确保 MySQL 数据库 `knowledge_graph` 存在，并已创建 `users`, `nodes`, `links` 表。
   *(注意：MyBatis 需要数据库表存在，若无自动建表脚本，请参考下方手动建表)*
2. **新增建表语句 (User)**:
   ```sql
   CREATE TABLE users (
       id BIGINT AUTO_INCREMENT PRIMARY KEY,
       username VARCHAR(50) UNIQUE NOT NULL,
       password VARCHAR(255) NOT NULL,
       created_at DATETIME
   );
   ```
3. 启动后端：
   ```bash
   cd f:\webclass\server
   mvn spring-boot:run
   ```

### 前端 (Frontend)
1. **安装新依赖** (Vue Router):
   ```bash
   cd f:\webclass\client
   npm install vue-router
   ```
   *(我也已经为您运行了安装命令)*
2. 启动前端：
   ```bash
   npm run dev
   ```
3. 浏览器访问：`http://localhost:5173`

## 3. 功能操作指引
1. **首页**: 点击 "Enter System" 或 "Join Network"。
2. **注册/登录**:
   - 输入用户名密码。
   - **点击验证码图片**可刷新，输入对应的 5 位字符。
3. **Dashboard (看板)**:
   - **导入**: 点击 "Import"，选择多个 `.md` 文件上传。
   - **寻路**: 点击工具栏 "Pathfinding" -> 点击起点 -> 点击终点 -> 弹窗显示路径。
   - **回放**: 点击 "Time Travel"，底部出现滑块，拖动查看演变。
