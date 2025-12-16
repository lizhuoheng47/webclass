<script setup>
import { useRouter } from 'vue-router';
const router = useRouter();
</script>

<template>
  <div class="home-container">
    <div class="hero">
        <h1 class="glitch" data-text="KNOWLEDGE NEXUS">KNOWLEDGE NEXUS</h1>
        <p class="subtitle">Your Digital Second Brain, Visualized.</p>
        
        <div class="features">
            <div class="feature-card">
                <div class="icon">🕸️</div>
                <h3>Dynamic Graph</h3>
                <p>Interactive force-directed visualization of your concepts.</p>
            </div>
            <div class="feature-card">
                <div class="icon">🤖</div>
                <h3>AI Copilot</h3>
                <p>Integrated AI assistance for context-aware learning.</p>
            </div>
            <div class="feature-card">
                <div class="icon">⏳</div>
                <h3>Time Travel</h3>
                <p>Replay the evolution of your knowledge base.</p>
            </div>
        </div>
        
        <div class="actions">
            <button class="btn-primary" @click="router.push('/login')">Enter System</button>
            <button class="btn-secondary" @click="router.push('/register')">Join Network</button>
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
    background: radial-gradient(circle at center, #1a1b26 0%, #000 100%);
    color: white;
    text-align: center;
}

.hero h1 {
    font-size: 4rem;
    letter-spacing: 10px;
    background: linear-gradient(to right, #00f2ea, #7000ff);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    margin-bottom: 1rem;
}

.subtitle {
    font-size: 1.5rem;
    color: #8b9bb4;
    margin-bottom: 4rem;
}

.features {
    display: flex;
    gap: 2rem;
    margin-bottom: 4rem;
}

.feature-card {
    background: rgba(255,255,255,0.05);
    padding: 2rem;
    border-radius: 16px;
    width: 200px;
    backdrop-filter: blur(10px);
    transition: transform 0.3s;
    border: 1px solid rgba(255,255,255,0.1);
}

.feature-card:hover {
    transform: translateY(-10px);
    border-color: #00f2ea;
}

.feature-card .icon {
    font-size: 3rem;
    margin-bottom: 1rem;
}

.actions {
    display: flex;
    gap: 1rem;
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
