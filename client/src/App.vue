<script setup>
import { ref, onMounted } from 'vue';
import axios from 'axios';
import GraphView from './components/GraphView.vue';
import Sidebar from './components/Sidebar.vue';

const graphData = ref({ nodes: [], links: [] });
const selectedNode = ref(null);

const fetchData = async () => {
    try {
        const res = await axios.get('/api/graph/data');
        graphData.value = res.data;
    } catch (e) {
        console.error("Failed to fetch graph data", e);
        // Fallback demo data for "WOW" effect if backend isn't running or empty
        graphData.value = {
            nodes: [
                { id: 1, title: "Java", content: "Platform independent language.", weight: 50, type: "Language" },
                { id: 2, title: "Spring Boot", content: "Java framework.", weight: 40, type: "Framework" },
                { id: 3, title: "JVM", content: "Java Virtual Machine.", weight: 30, type: "Concept" },
                { id: 4, title: "Vue.js", content: "Progressive JS Framework.", weight: 45, type: "Framework" },
                { id: 5, title: "JavaScript", content: "Web scripting language.", weight: 50, type: "Language" }
            ],
            links: [
                { sourceId: 2, targetId: 1, relationType: "Base" },
                { sourceId: 1, targetId: 3, relationType: "Runs on" },
                { sourceId: 4, targetId: 5, relationType: "Base" }
            ]
        };
    }
};

const handleNodeClick = (node) => {
    // ECharts returns data in a structure, we need the original object
    selectedNode.value = node.originalData || node; 
};

onMounted(() => {
    fetchData();
});
</script>

<template>
  <div class="app-layout">
    <!-- Navbar / Header -->
    <header class="glass-panel top-bar">
        <div class="logo">🔮 Knowledge Nexus</div>
        <div class="stats">
            <span>Nodes: {{ graphData.nodes.length }}</span>
            <span>Links: {{ graphData.links.length }}</span>
        </div>
    </header>

    <!-- Main Graph Area -->
    <main class="graph-area">
        <GraphView :graphData="graphData" @nodeClick="handleNodeClick" />
    </main>

    <!-- Right Sidebar -->
    <Sidebar :node="selectedNode" />
  </div>
</template>

<style scoped>
.app-layout {
    position: relative;
    width: 100vw;
    height: 100vh;
    display: flex;
    flex-direction: column;
}

.top-bar {
    position: absolute;
    top: 20px;
    left: 20px;
    right: 400px; /* Leave space for sidebar */
    height: 60px;
    z-index: 10;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 24px;
}

.logo {
    font-size: 20px;
    font-weight: 700;
    background: linear-gradient(90deg, #fff, var(--primary));
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
}

.stats {
    display: flex;
    gap: 20px;
    font-size: 14px;
    color: var(--text-muted);
}

.graph-area {
    width: 100%;
    height: 100%;
}
</style>
