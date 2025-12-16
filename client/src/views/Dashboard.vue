<script setup>
import { ref, onMounted, computed, watch } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';
import GraphView from '../components/GraphView.vue';
import Sidebar from '../components/Sidebar.vue';

const router = useRouter();
const graphData = ref({ nodes: [], links: [] });
const selectedNode = ref(null);
const fileInput = ref(null);

// Time Travel State
const timeTravelMode = ref(false);
const timeProgress = ref(100);

// Pathfinding State
const pathfindingMode = ref(false);
const startNodeId = ref(null);
const endNodeId = ref(null);

const fetchData = async () => {
    try {
        const res = await axios.get('/api/graph/data');
        graphData.value = res.data;
    } catch (e) {
        console.error("Failed to fetch data");
    }
};

const handleLogout = () => {
    localStorage.removeItem('token');
    router.push('/');
};

const triggerImport = () => fileInput.value.click();

const handleFileUpload = async (event) => {
    const files = event.target.files;
    if (!files.length) return;
    
    const formData = new FormData();
    for (let i = 0; i < files.length; i++) {
        formData.append('file', files[i]);
    }
    
    try {
        await axios.post('/api/files/import', formData);
        alert('Import successful!');
        fetchData();
    } catch (e) {
        alert('Import failed');
    }
};

const triggerExport = () => {
    window.location.href = 'http://localhost:8080/api/files/export';
};

// Filtered data for Time Travel
const displayData = computed(() => {
    if (!timeTravelMode.value) return graphData.value;
    
    // Sort nodes by time (assuming ID is proxy for time or use createdAt)
    const allNodes = [...graphData.value.nodes].sort((a,b) => a.id - b.id);
    const splitIndex = Math.floor((timeProgress.value / 100) * allNodes.length);
    const visibleNodes = allNodes.slice(0, splitIndex);
    const visibleNodeIds = new Set(visibleNodes.map(n => n.id));
    
    const visibleLinks = graphData.value.links.filter(l => 
        visibleNodeIds.has(l.sourceId) && visibleNodeIds.has(l.targetId)
    );
    
    return { nodes: visibleNodes, links: visibleLinks };
});

const handleNodeClick = async (node) => {
    if (pathfindingMode.value) {
        if (!startNodeId.value) {
            startNodeId.value = node.id;
            alert(`Start node set: ${node.name}. Click another node to find path.`);
        } else {
            endNodeId.value = node.id;
            alert(`End node set: ${node.name}. Calculating path...`);
            // Call API
            try {
                const res = await axios.get(`/api/graph/path?startId=${startNodeId.value}&endId=${endNodeId.value}`);
                // TODO: Highlight path (For now just log/alert)
                const names = res.data.map(n => n.title).join(' -> ');
                alert(`Path found: ${names}`);
                startNodeId.value = null;
                endNodeId.value = null;
                pathfindingMode.value = false;
            } catch (e) {
                alert("No path found.");
            }
        }
    } else {
        selectedNode.value = node;
    }
};

onMounted(fetchData);
</script>

<template>
  <div class="app-layout">
    <!-- Navbar -->
    <header class="glass-panel top-bar">
        <div class="brand" @click="router.push('/')">🔮 Knowledge Nexus</div>
        
        <div class="toolbar">
            <button class="icon-btn" @click="timeTravelMode = !timeTravelMode" :class="{active: timeTravelMode}">
                ⏳ Time Travel
            </button>
            <button class="icon-btn" @click="pathfindingMode = !pathfindingMode" :class="{active: pathfindingMode}">
                🧭 Pathfinding
            </button>
            <div class="divider"></div>
            <button class="icon-btn" @click="triggerImport">📥 Import</button>
            <input type="file" ref="fileInput" multiple accept=".md" style="display:none" @change="handleFileUpload" />
            <button class="icon-btn" @click="triggerExport">📤 Export</button>
            <button class="icon-btn danger" @click="handleLogout">Exit</button>
        </div>
    </header>

    <!-- Time Travel Slider -->
    <div v-if="timeTravelMode" class="time-slider glass-panel">
        <span>Timeline</span>
        <input type="range" v-model="timeProgress" min="0" max="100" />
    </div>

    <main class="graph-area">
        <GraphView :graphData="displayData" @nodeClick="handleNodeClick" />
    </main>

    <Sidebar :node="selectedNode" />
  </div>
</template>

<style scoped>
.app-layout { position: relative; width: 100vw; height: 100vh; display: flex; flex-direction: column; }
.top-bar { position: absolute; top: 10px; left: 10px; right: 10px; height: 60px; z-index: 20; display: flex; align-items: center; justify-content: space-between; padding: 0 20px; }
.brand { font-weight: bold; cursor: pointer; color: var(--primary); }
.toolbar { display: flex; gap: 10px; align-items: center; }
.divider { width: 1px; height: 20px; background: var(--border); margin: 0 5px; }
.icon-btn { background: transparent; border: 1px solid var(--border); color: var(--text-muted); padding: 5px 12px; border-radius: 6px; cursor: pointer; transition: all 0.2s; font-size: 0.9rem; }
.icon-btn:hover { border-color: var(--primary); color: white; }
.icon-btn.active { background: var(--primary); color: black; border-color: var(--primary); }
.icon-btn.danger:hover { border-color: #ff4757; color: #ff4757; }
.graph-area { width: 100%; height: 100%; }
.time-slider { position: absolute; bottom: 30px; left: 50%; transform: translateX(-50%); width: 400px; padding: 15px; display: flex; gap: 15px; align-items: center; z-index: 20; }
.time-slider input { width: 100%; }
</style>
