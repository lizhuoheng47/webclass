<script setup>
import Layout from '../components/Layout.vue';
import { ref, onMounted } from 'vue';
import axios from 'axios';
import { useRouter } from 'vue-router';

const router = useRouter();
const stats = ref({ nodes: 0, links: 0, users: 0 });
const userInfo = ref({ username: 'User', avatar: '', createdAt: '' });

const loadData = async () => {
    try {
        const token = localStorage.getItem('token');
        const headers = { Authorization: `Bearer ${token}` };
        
        const [statsRes, userRes] = await Promise.all([
            axios.get('/api/user/stats', { headers }),
            axios.get('/api/user/me', { headers })
        ]);
        
        stats.value = statsRes.data;
        userInfo.value = userRes.data;
    } catch (e) {
        console.error("Load failed", e);
    }
};

onMounted(loadData);
</script>

<template>
  <Layout>
    <div class="dashboard-content">
        <header class="welcome-header glass-panel">
            <div class="user-info">
                <img :src="userInfo.avatar" class="avatar-lg" />
                <div>
                    <h1>早安，{{ userInfo.username }}</h1>
                    <p>准备好探索今天的知识宇宙了吗？</p>
                </div>
            </div>
            <button class="btn-primary" @click="router.push('/graph')">🚀 进入图谱空间</button>
        </header>

        <div class="stats-grid">
            <div class="stat-card glass-panel" style="--delay: 0.1s">
                <div class="icon">🌟</div>
                <div class="num">{{ stats.nodes }}</div>
                <div class="label">知识节点</div>
                <div class="bg-glow"></div>
            </div>
            <div class="stat-card glass-panel" style="--delay: 0.2s">
                <div class="icon">🔗</div>
                <div class="num">{{ stats.links }}</div>
                <div class="label">思维连接</div>
                <div class="bg-glow purple"></div>
            </div>
            <div class="stat-card glass-panel" style="--delay: 0.3s">
                <div class="icon">👥</div>
                <div class="num">{{ stats.users }}</div>
                <div class="label">探索者</div>
                <div class="bg-glow blue"></div>
            </div>
        </div>
        
        <!-- Placeholder for Activity Feed or Graph Preview -->
        <div class="activity-section glass-panel">
            <h3>📈由于您刚刚加入，暂无更多活动数据。建议您前往图谱页面添加一些新想法！</h3>
        </div>
    </div>
  </Layout>
</template>

<style scoped>
.dashboard-content { height: 100%; display: flex; flex-direction: column; gap: 20px; overflow-y: auto; padding-right: 5px; }

.welcome-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 30px;
    border-radius: 20px;
}
.user-info { display: flex; align-items: center; gap: 20px; }
.avatar-lg { width: 80px; height: 80px; border-radius: 50%; border: 3px solid #00f2ea; }
h1 { margin: 0; font-size: 2rem; }
p { color: var(--text-muted); margin: 5px 0 0 0; }

.stats-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; }
.stat-card {
    position: relative;
    padding: 30px;
    border-radius: 20px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    overflow: hidden;
    animation: slideUp 0.6s ease-out backwards;
    animation-delay: var(--delay);
}
.stat-card .icon { font-size: 2.5rem; margin-bottom: 10px; z-index: 2; }
.stat-card .num { font-size: 3rem; font-weight: bold; z-index: 2; }
.stat-card .label { color: var(--text-muted); z-index: 2; }
.bg-glow { position: absolute; top: -50%; left: -50%; width: 200%; height: 200%; background: radial-gradient(circle, rgba(0, 242, 234, 0.1) 0%, transparent 70%); z-index: 1; pointer-events: none; }
.bg-glow.purple { background: radial-gradient(circle, rgba(112, 0, 255, 0.15) 0%, transparent 70%); }
.bg-glow.blue { background: radial-gradient(circle, rgba(0, 100, 255, 0.15) 0%, transparent 70%); }

.activity-section { flex: 1; padding: 30px; border-radius: 20px; display: flex; align-items: center; justify-content: center; color: var(--text-muted); }

@keyframes slideUp {
    from { opacity: 0; transform: translateY(20px); }
    to { opacity: 1; transform: translateY(0); }
}
</style>
