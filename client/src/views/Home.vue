<script setup>
import { useRouter } from 'vue-router';
const router = useRouter();
</script>

<template>
  <div class="home-container">
    <div class="hero">
        <h1 class="glitch" data-text="知识星图">知识星图</h1>
        <p class="subtitle">您的数字大脑，可视化呈现。</p>
        
        <div class="features">
            <div class="feature-card">
                <div class="icon">🕸️</div>
                <h3>动态图谱</h3>
                <p>交互式力导向图，直观展示您的知识概念。</p>
            </div>
            <div class="feature-card">
                <div class="icon">🤖</div>
                <h3>AI 智能助手</h3>
                <p>集成 AI 辅助，提供上下文感知的学习支持。</p>
            </div>
            <div class="feature-card">
                <div class="icon">⏳</div>
                <h3>时空回放</h3>
                <p>重演知识库的演化历程。</p>
            </div>
        </div>
        
        <div class="actions">
            <button class="btn-primary" @click="router.push('/login')">进入系统</button>
            <button class="btn-secondary" @click="router.push('/register')">加入网络</button>
        </div>
    </div>
  </div>
</template>

<style scoped>
.home-container {
    height: 100vh;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: var(--text-main);
    text-align: center;
}

.hero h1 {
    font-size: 4rem;
    letter-spacing: 1px;
    background: linear-gradient(to right, #007aff, #5856d6);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    margin-bottom: 1rem;
}

.subtitle {
    font-size: 1.5rem;
    color: var(--text-muted);
    margin-bottom: 4rem;
}

.features {
    display: flex;
    gap: 2rem;
    margin-bottom: 4rem;
}

.feature-card {
    background: rgba(255,255,255,0.4);
    padding: 2rem;
    border-radius: 16px;
    width: 200px;
    backdrop-filter: blur(10px);
    transition: transform 0.3s;
    border: 1px solid rgba(255,255,255,0.8);
    box-shadow: 0 4px 15px rgba(0,0,0,0.05);
}

.feature-card:hover {
    transform: translateY(-10px);
    border-color: var(--primary);
}

.feature-card .icon {
    font-size: 3rem;
    margin-bottom: 1rem;
}

.actions {
    display: flex;
    gap: 1rem;
    justify-content: center;
}

.btn-secondary {
    background: transparent;
    border: 1px solid #7000ff;
    color: #7000ff;
    padding: 10px 24px;
    border-radius: 8px;
    cursor: pointer;
    font-weight: 600;
}
.btn-secondary:hover {
    background: rgba(112, 0, 255, 0.1);
}
</style>
