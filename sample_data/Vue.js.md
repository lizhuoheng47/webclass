# Vue.js

**Vue.js** (读音 /vjuː/，类似于 view) 是一套用于构建用户界面的渐进式框架。

## 核心特性
1. **声明式渲染**: Vue 基于标准 HTML 拓展了一套模板语法，允许我们声明式地描述最终输出的 HTML 和 JavaScript 状态之间的关系。
2. **响应性**: Vue 会自动跟踪 JavaScript 状态变化，并在改变发生时响应式地更新 DOM。

## 示例
```javascript
import { createApp } from 'vue'

createApp({
  data() {
    return {
      count: 0
    }
  }
}).mount('#app')
```

## 生态系统
- **Vue Router**: Vue.js 的官方路由。
- **Pinia**: 符合直觉的 Vue.js 状态管理库。
