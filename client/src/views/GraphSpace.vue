<script setup>
import { ref, onMounted, computed, watch } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';
import GraphView from '../components/GraphView.vue';
import Sidebar from '../components/Sidebar.vue';
import Layout from '../components/Layout.vue';

const router = useRouter();
const graphData = ref({ nodes: [], links: [] });
const selectedNode = ref(null);
const fileInput = ref(null);
const chartRef = ref(null);

// Search State
const searchQuery = ref('');
const searchResults = computed(() => {
    if (!searchQuery.value) return [];
    const q = searchQuery.value.toLowerCase();
    return graphData.value.nodes.filter(n => 
        (n.title && n.title.toLowerCase().includes(q)) || 
        (n.content && n.content.toLowerCase().includes(q))
    );
});

const handleSearchSelect = (node) => {
    selectedNode.value = node;
    chartRef.value.highlightNode(node.id);
    searchQuery.value = ''; // Clear search
};

// Time Travel State
const timeTravelMode = ref(false);
const timeProgress = ref(100);

// Pathfinding State
const pathfindingMode = ref(false);
const startNodeId = ref(null);
const endNodeId = ref(null);

// Link Creation State
const linkCreationMode = ref(false);
const linkSourceNode = ref(null);

const fetchData = async () => {
    try {
        const res = await axios.get('/api/graph/data');
        graphData.value = res.data;
    } catch (e) {
        console.error("Failed to fetch data");
    }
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
        alert('导入成功！');
        fetchData();
    } catch (e) {
        alert('导入失败');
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
    if (linkCreationMode.value) {
        if (!linkSourceNode.value) {
            linkSourceNode.value = node;
            alert(`已选择起点: ${node.title}。请点击另一个节点以建立连接。`);
        } else {
            if (linkSourceNode.value.id === node.id) {
                alert("不能连接自己！");
                return;
            }
            try {
                await axios.post('/api/links', {
                    sourceId: linkSourceNode.value.id,
                    targetId: node.id,
                    relationType: 'manual'
                });
                alert(`连接成功: ${linkSourceNode.value.title} -> ${node.title}`);
                linkSourceNode.value = null;
                // linkCreationMode.value = false; // Optional: keep mode on for multiple links
                fetchData();
            } catch (e) {
                alert("连接失败");
            }
        }
    } else if (pathfindingMode.value) {
        if (!startNodeId.value) {
            startNodeId.value = node.id;
            alert(`起点已设置: ${node.title}。请点击另一个节点以寻找路径。`);
        } else {
            endNodeId.value = node.id;
            alert(`终点已设置: ${node.title}。正在计算路径...`);
            // Call API
            try {
                const res = await axios.get(`/api/graph/path?startId=${startNodeId.value}&endId=${endNodeId.value}`);
                // TODO: Highlight path (For now just log/alert)
                const names = res.data.map(n => n.title).join(' -> ');
                alert(`发现路径: ${names}`);
                startNodeId.value = null;
                endNodeId.value = null;
                pathfindingMode.value = false;
            } catch (e) {
                alert("未找到路径。");
            }
        }
    } else {
        selectedNode.value = node;
    }
};

const showAddNodeModal = ref(false);
const newNodeForm = ref({ title: '', content: '' });

const createNode = async () => {
    if (!newNodeForm.value.title) return alert('标题不能为空');
    try {
        await axios.post('/api/nodes', {
            title: newNodeForm.value.title,
            content: newNodeForm.value.content,
            type: 'manual',
            weight: 1
        });
        alert('节点创建成功！');
        showAddNodeModal.value = false;
        newNodeForm.value = { title: '', content: '' };
        fetchData();
    } catch (e) {
        alert('创建失败');
    }
};

const handleNodeUpdate = (updatedNode) => {
    selectedNode.value = { ...selectedNode.value, ...updatedNode };
    fetchData();
};

onMounted(fetchData);
</script>

<template>
  <Layout>
    <div class="graph-page-container">
        <!-- Toolbar (Floating) -->
        <div class="glass-panel toolbar-floating">
            <div class="search-box">
                <input v-model="searchQuery" placeholder="🔍 搜索节点..." />
                <div v-if="searchQuery" class="search-results glass-panel">
                     <div v-for="node in searchResults" :key="node.id" class="result-item" @click="handleSearchSelect(node)">
                         {{ node.title }}
                     </div>
                     <div v-if="searchResults.length === 0" class="result-item empty">无结果</div>
                </div>
            </div>
            
            <div class="divider"></div>
            
            <div class="toolbar-group">
                <button class="icon-btn" @click="timeTravelMode = !timeTravelMode" :class="{active: timeTravelMode}">
                    ⏳ 时空回放
                </button>
                <button class="icon-btn" @click="pathfindingMode = !pathfindingMode" :class="{active: pathfindingMode}">
                    🧭 路径探索
                </button>
            </div>
            <div class="divider"></div>
            <div class="toolbar-group">
                <button class="icon-btn" @click="linkCreationMode = !linkCreationMode; linkSourceNode = null" :class="{active: linkCreationMode}">
                    🔗 连线
                </button>
                <button class="icon-btn" @click="showAddNodeModal = true">➕ 添加</button>
                <button class="icon-btn" @click="triggerImport">📥 导入</button>
                <input type="file" ref="fileInput" multiple accept=".md" style="display:none" @change="handleFileUpload" />
                <button class="icon-btn" @click="triggerExport">📤 导出</button>
            </div>
        </div>

        <!-- Time Travel Slider -->
        <div v-if="timeTravelMode" class="time-slider glass-panel">
            <span>时间轴</span>
            <input type="range" v-model="timeProgress" min="0" max="100" />
        </div>

        <main class="graph-area">
            <GraphView ref="chartRef" :graphData="displayData" @nodeClick="handleNodeClick" />
        </main>

        <Sidebar :node="selectedNode" @nodeUpdated="handleNodeUpdate" />

        <!-- Add Node Modal -->
        <div v-if="showAddNodeModal" class="modal-overlay" @click.self="showAddNodeModal = false">
            <div class="modal-content glass-panel">
                <h3>创建新节点</h3>
                <div class="form-group">
                    <label>标题</label>
                    <input v-model="newNodeForm.title" placeholder="节点名称" />
                </div>
                <div class="form-group">
                    <label>内容</label>
                    <textarea v-model="newNodeForm.content" placeholder="支持 Markdown 格式..." rows="5"></textarea>
                </div>
                <div class="modal-actions">
                    <button class="btn-primary" @click="createNode">创建</button>
                    <button class="icon-btn" @click="showAddNodeModal = false">取消</button>
                </div>
            </div>
        </div>
    </div>
  </Layout>
</template>

<style scoped>
.graph-page-container { position: relative; width: 100%; height: 100%; border-radius: 20px; overflow: hidden; }
.toolbar-floating { position: absolute; top: 20px; left: 20px; z-index: 20; display: flex; align-items: center; padding: 10px 20px; gap: 15px; border-radius: 12px; }
.search-box { position: relative; width: 200px; }
.search-results { position: absolute; top: 100%; left: 0; width: 100%; margin-top: 10px; padding: 10px 0; max-height: 300px; overflow-y: auto; background: var(--glass-bg); backdrop-filter: blur(10px); }
.result-item { padding: 8px 15px; cursor: pointer; transition: background 0.2s; }
.result-item:hover { background: rgba(0,0,0,0.05); color: var(--primary); }
.result-item.empty { color: var(--text-muted); cursor: default; }

.toolbar-group { display: flex; gap: 10px; }
.divider { width: 1px; height: 20px; background: var(--border); }
.icon-btn { background: transparent; border: 1px solid var(--border); color: var(--text-muted); padding: 5px 12px; border-radius: 6px; cursor: pointer; transition: all 0.2s; font-size: 0.9rem; }
.icon-btn:hover { border-color: var(--primary); color: white; }
.icon-btn.active { background: var(--primary); color: black; border-color: var(--primary); }

.graph-area { width: 100%; height: 100%; }
.time-slider { position: absolute; bottom: 30px; left: 50%; transform: translateX(-50%); width: 400px; padding: 15px; display: flex; gap: 15px; align-items: center; z-index: 20; }
.time-slider input { width: 100%; }

.modal-overlay { position: fixed; top: 0; left: 0; width: 100vw; height: 100vh; background: rgba(0,0,0,0.3); z-index: 100; display: flex; align-items: center; justify-content: center; backdrop-filter: blur(5px); }
.modal-content { width: 400px; padding: 30px; display: flex; flex-direction: column; gap: 15px; }
.modal-content textarea { width: 100%; padding: 10px; border-radius: 10px; border: 1px solid rgba(0,0,0,0.1); background: rgba(255,255,255,0.5); resize: vertical; font-family: inherit; }
.modal-content textarea:focus { background: white; border-color: var(--primary); outline: none; }
.modal-actions { display: flex; gap: 10px; justify-content: flex-end; margin-top: 10px; }
</style>
