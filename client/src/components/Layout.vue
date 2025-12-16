<script setup>
import { computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';

const router = useRouter();
const route = useRoute();

const menuItems = [
    { name: '仪表盘', path: '/dashboard', icon: '📊' },
    { name: '知识图谱', path: '/graph', icon: '🕸️' },
    { name: '个人中心', path: '/profile', icon: '👤' },
];

const handleLogout = () => {
    localStorage.removeItem('token');
    router.push('/');
};

const currentPath = computed(() => route.path);
</script>

<template>
  <div class="layout-container">
    <!-- Glass Sidebar -->
    <aside class="sidebar glass-panel">
        <div class="brand">
            🔮 知识星图
        </div>
        
        <nav class="menu">
            <div 
                v-for="item in menuItems" 
                :key="item.path" 
                class="menu-item" 
                :class="{ active: currentPath === item.path }"
                @click="router.push(item.path)"
            >
                <span class="icon">{{ item.icon }}</span>
                <span>{{ item.name }}</span>
            </div>
        </nav>
        
        <div class="footer">
            <button class="logout-btn" @click="handleLogout">退出登录</button>
        </div>
    </aside>

    <!-- Main Content Area -->
    <main class="content-area">
        <slot></slot>
    </main>
  </div>
</template>

<style scoped>
.layout-container {
    display: flex;
    height: 100vh;
    width: 100vw;
    overflow: hidden;
    background: radial-gradient(circle at 10% 20%, #1a1b26 0%, black 100%);
}

.sidebar {
    width: 260px;
    height: 95vh;
    margin: 2.5vh 0 2.5vh 20px;
    display: flex;
    flex-direction: column;
    padding: 20px;
    z-index: 100;
}

.brand {
    font-size: 1.5rem;
    font-weight: bold;
    background: linear-gradient(90deg, #00f2ea, #7000ff);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    padding-bottom: 30px;
    border-bottom: 1px solid rgba(255,255,255,0.1);
    margin-bottom: 20px;
}

.menu {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 10px;
}

.menu-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 16px;
    border-radius: 12px;
    cursor: pointer;
    color: var(--text-muted);
    transition: all 0.3s;
}

.menu-item:hover {
    background: rgba(255,255,255,0.05);
    color: white;
}

.menu-item.active {
    background: linear-gradient(90deg, rgba(0, 242, 234, 0.1), transparent);
    border-left: 3px solid #00f2ea;
    color: #00f2ea;
    padding-left: 13px; /* Compensate border */
}

.footer {
    border-top: 1px solid rgba(255,255,255,0.1);
    padding-top: 20px;
}

.logout-btn {
    width: 100%;
    background: transparent;
    border: 1px solid rgba(255, 71, 87, 0.5);
    color: #ff4757;
    padding: 10px;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.2s;
}
.logout-btn:hover {
    background: rgba(255, 71, 87, 0.1);
}

.content-area {
    flex: 1;
    padding: 2.5vh 20px;
    overflow: hidden;
    position: relative;
}
</style>
