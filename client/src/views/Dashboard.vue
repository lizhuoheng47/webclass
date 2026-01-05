<script setup>
import Layout from '../components/Layout.vue';
import { ref, onMounted } from 'vue';
import axios from 'axios';
import { useRouter } from 'vue-router';

const router = useRouter();
const stats = ref({ nodes: 0, links: 0, users: 0 });
const userInfo = ref({ username: 'User', avatar: '', createdAt: '' });
const notebooks = ref([]);

const loadData = async () => {
    try {
        const token = localStorage.getItem('token');
        const headers = { Authorization: `Bearer ${token}` };
        
        // 先获取用户信息
        const userRes = await axios.get('/api/user/me', { headers });
        userInfo.value = userRes.data;
        console.log("获取到的用户信息:", userRes.data);
        console.log("用户ID:", userRes.data.id);
        
        // 然后使用用户ID获取其他数据
        const [statsRes, nbRes] = await Promise.all([
            axios.get(`/api/stats/dashboard?userId=${userRes.data.id}`, { headers }),
            axios.get(`/api/notebooks?userId=${userRes.data.id}`, { headers }) // Fetch recent notebooks
        ]);
        
        console.log("获取到的统计数据:", statsRes.data);
        stats.value = statsRes.data;
        userInfo.value = userRes.data;
        // 按更新时间排序，显示最近一次更新的笔记本
        notebooks.value = nbRes.data.sort((a, b) => {
            // 确保正确解析时间戳
            const dateA = a.updatedAt instanceof Date ? a.updatedAt : new Date(a.updatedAt);
            const dateB = b.updatedAt instanceof Date ? b.updatedAt : new Date(b.updatedAt);
            // 降序排序，最新的在前
            return dateB.getTime() - dateA.getTime();
        }).slice(0, 3);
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
                    <h1>你好，{{ userInfo.username }}</h1>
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
        
        <!-- Recent Notebooks Section -->
        <div class="notebooks-section glass-panel">
            <div class="section-header">
                <h3>📚 最近的笔记本</h3>
                <button class="btn-text" @click="router.push('/notebooks')">查看全部 →</button>
            </div>
            
            <div v-if="notebooks.length === 0" class="empty-state">
                暂无笔记本，快去创建一个吧！
            </div>
            
            <div class="nb-grid" v-else>
                <div v-for="nb in notebooks" :key="nb.id" class="nb-card" @click="router.push(`/notebooks/${nb.id}`)">
                    <div class="nb-icon">📘</div>
                    <div class="nb-info">
                        <h4>{{ nb.name }}</h4>
                        <span>{{ new Date(nb.createdAt).toLocaleDateString() }}</span>
                    </div>
                </div>
            </div>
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

.notebooks-section {
    flex: 1;
    padding: 20px;
    border-radius: 20px;
    display: flex;
    flex-direction: column;
}

.section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
}

.btn-text {
    background: none;
    border: none;
    color: var(--primary);
    cursor: pointer;
    font-weight: 500;
}

.nb-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: 15px;
}

.nb-card {
    background: rgba(255,255,255,0.5);
    border-radius: 12px;
    padding: 15px;
    display: flex;
    align-items: center;
    gap: 15px;
    cursor: pointer;
    transition: all 0.2s;
}

.nb-card:hover {
    background: white;
    transform: translateY(-2px);
    box-shadow: 0 5px 15px rgba(0,0,0,0.05);
}

.nb-icon { font-size: 1.5rem; }

.nb-info h4 { margin: 0; font-size: 1rem; color: var(--text-main); }
.nb-info span { font-size: 0.8rem; color: var(--text-muted); }

.empty-state {
    text-align: center;
    color: var(--text-muted);
    padding: 30px;
}

@keyframes slideUp {
    from { opacity: 0; transform: translateY(20px); }
    to { opacity: 1; transform: translateY(0); }
}
</style>
