<script setup>
import { ref, onMounted, computed, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import NotebookService from '../api/notebook.js';
import TreeNode from '../components/TreeNode.vue';
import GraphView from '../components/GraphView.vue';

const route = useRoute();
const router = useRouter();
const notebook = ref(null);
const treeData = ref([]);
const graphData = ref({ nodes: [], links: [] });
const loading = ref(true);

// View Mode: 'tree' or 'graph'
const viewMode = ref('tree');

// Selected Node & Content
const selectedNode = ref(null);
const recursiveContent = ref('');
const loadingContent = ref(false);

// Delete Modal State
const showDeleteConfirm = ref(false);
const nodeToDelete = ref(null);

onMounted(async () => {
    loading.value = true;
    try {
        const nbId = route.params.id;
        const nbRes = await NotebookService.getNotebook(nbId);
        notebook.value = nbRes.data;
        
        await loadNodes(nbId);
        await loadGraphData(nbId);
    } catch (error) {
        console.error("加载失败", error);
    } finally {
        loading.value = false;
    }
});

const loadNodes = async (notebookId) => {
    const nodesRes = await NotebookService.getNotebookNodes(notebookId);
    treeData.value = buildTree(nodesRes.data);
};

const loadGraphData = async (notebookId) => {
    try {
        const res = await NotebookService.getNotebookGraph(notebookId);
        graphData.value = res.data;
    } catch (e) {
        console.error("加载图谱数据失败", e);
    }
};

const buildTree = (nodes) => {
    const map = {};
    const roots = [];
    nodes.sort((a, b) => (a.ordering || 0) - (b.ordering || 0) || a.id - b.id);
    nodes.forEach(node => { map[node.id] = { ...node, children: [] }; });
    nodes.forEach(node => {
        if (node.parentId && map[node.parentId]) {
            map[node.parentId].children.push(map[node.id]);
        } else {
            roots.push(map[node.id]);
        }
    });
    return roots;
};



// Navigation State
const currentParent = ref(null); // The node we are currently "inside" (null = root)
const breadcrumbs = ref([{ id: null, title: '笔记本根目录' }]);

// Computed: Nodes to display in Left Panel (Drill-down)
const currentLevelNodes = computed(() => {
    if (!currentParent.value) {
        // Show Roots (nodes with no parent)
        return treeData.value; // treeData already contains roots from buildTree
    }
    // Find current parent in the full map or searching tree? 
    // Since buildTree returns roots with nesting, we need to find the node object.
    // Let's create a flat map for easy lookup.
    return currentParent.value.children || [];
});

const handleNodeClick = (node) => {
    // Single Click: Select for Content View (Right Panel)
    handleNodeSelect(node);
};

const handleNodeEnter = (node) => {
    // Action: Enter the node (Drill Down)
    if (node.children && node.children.length > 0) {
        currentParent.value = node;
        breadcrumbs.value.push({ id: node.id, title: node.title });
        // Also select it for content view
        handleNodeSelect(node);
    } else {
        // If leaf, just select
        handleNodeSelect(node);
    }
};

const navigateBack = () => {
    if (breadcrumbs.value.length <= 1) return;
    breadcrumbs.value.pop();
    const prevId = breadcrumbs.value[breadcrumbs.value.length - 1].id;
    
    // Find the node object for prevId
    if (prevId === null) {
        currentParent.value = null;
    } else {
        // We need to find the node instance in our data
        // Helper to find node by ID in tree
        currentParent.value = findNodeById(treeData.value, prevId);
    }
};

const navigateToBreadcrumb = (index) => {
    breadcrumbs.value = breadcrumbs.value.slice(0, index + 1);
    const targetId = breadcrumbs.value[breadcrumbs.value.length - 1].id;
    if (targetId === null) {
        currentParent.value = null;
    } else {
        currentParent.value = findNodeById(treeData.value, targetId);
    }
};

const findNodeById = (nodes, id) => {
    for (const node of nodes) {
        if (node.id === id) return node;
        if (node.children) {
            const found = findNodeById(node.children, id);
            if (found) return found;
        }
    }
    return null;
};

const handleNodeSelect = async (node) => {
    selectedNode.value = node;
    loadingContent.value = true;
    recursiveContent.value = '';
    
    try {
        const res = await NotebookService.getRecursiveContent(node.id);
        recursiveContent.value = res.data.content;
    } catch (e) {
        recursiveContent.value = "加载内容失败";
    } finally {
        loadingContent.value = false;
    }
};

const onRequestDelete = (node) => {
    nodeToDelete.value = node;
    showDeleteConfirm.value = true;
};

const confirmDelete = async (deleteChildren) => {
    if (!nodeToDelete.value) return;
    try {
        await NotebookService.deleteNode(nodeToDelete.value.id, deleteChildren);
        showDeleteConfirm.value = false;
        nodeToDelete.value = null;
        selectedNode.value = null; 
        const nbId = route.params.id;
        await loadNodes(nbId);
        await loadGraphData(nbId);
    } catch (error) {
        alert("删除失败");
    }
};


const cancelDelete = () => {
    showDeleteConfirm.value = false;
    nodeToDelete.value = null;
};

// Markdown Rendering (Simple wrapper)
const renderedContent = computed(() => {
    if (!recursiveContent.value) return '';
    // If marked is installed globally or imported:
    // return marked.parse(recursiveContent.value);
    return recursiveContent.value; // Return raw for now if marked not surely available, but <pre> handles it.
});
</script>

<template>
  <div class="notebook-detail">
    <div class="header glass-panel" v-if="notebook">
        <div class="header-left">
            <button class="back-btn" @click="router.push('/notebooks')">←</button>
            <div class="title-section">
                <h1>{{ notebook.name }}</h1>
                <p>{{ notebook.description }}</p>
            </div>
        </div>
        <div class="view-switcher">
            <button :class="{active: viewMode === 'tree'}" @click="viewMode = 'tree'">🌳 目录视图</button>
            <button :class="{active: viewMode === 'graph'}" @click="viewMode = 'graph'">🕸️ 内部图谱</button>
        </div>
    </div>

    <div class="main-content">
        <!-- LEFT: Navigation (Drill-down) -->
        <div class="explorer-pane glass-panel">
            <div v-if="loading" class="loading">加载中...</div>
            
            <!-- Breadcrumbs -->
            <div class="breadcrumbs" v-if="viewMode === 'tree'">
                <button v-if="currentParent" class="nav-back-btn" @click="navigateBack">⬅️ 返回上一级</button>
                <div class="crumb-list">
                    <span v-for="(crumb, index) in breadcrumbs" :key="index" 
                          class="crumb" :class="{active: index === breadcrumbs.length - 1}"
                          @click="navigateToBreadcrumb(index)">
                        {{ crumb.title }}
                    </span>
                </div>
            </div>

            <!-- List View (Drill-down) -->
            <div v-if="viewMode === 'tree'" class="tree-wrapper h-full">
                <div v-if="currentLevelNodes.length === 0" class="empty-state">
                    {{ currentParent ? '此节点无子内容' : '暂无节点，请先导入' }}
                </div>
                
                <div class="drill-list">
                    <div v-for="node in currentLevelNodes" :key="node.id" 
                         class="drill-item" 
                         :class="{active: selectedNode && selectedNode.id === node.id}"
                         @click="handleNodeClick(node)"
                    >
                        <div class="d-icon">📄</div>
                        <div class="d-info">
                            <div class="d-title">{{ node.title }}</div>
                            <div class="d-meta" v-if="node.children && node.children.length > 0">
                                {{ node.children.length }} 个子项
                            </div>
                        </div>
                        <button v-if="node.children && node.children.length > 0" 
                                class="enter-btn" 
                                @click.stop="handleNodeEnter(node)">
                            进入 ➡️
                        </button>
                    </div>
                </div>
            </div>
            
            <!-- Graph View -->
            <div v-else-if="viewMode === 'graph'" class="graph-wrapper h-full">
                 <GraphView :graphData="graphData" isRadial @nodeClick="handleNodeClick" />
            </div>
        </div>

        <!-- RIGHT: Content Reader -->
        <div class="reader-pane glass-panel">
            <div v-if="!selectedNode" class="empty-reader">
                <div class="icon">👈</div>
                <h3>选择一个节点</h3>
                <p>点击左侧的节点或图谱，查看包含所有子节点的完整知识内容。</p>
            </div>
            <div v-else class="content-wrapper">
                <div class="reader-header">
                    <h2>{{ selectedNode.title }}</h2>
                    <span class="badge">知识聚合视图</span>
                </div>
                <div class="reader-body">
                    <div v-if="loadingContent" class="loading-sm">加载聚合内容...</div>
                    <div v-else class="markdown-body">
                        <!-- Use pre-wrap to preserve formatting if no markdown parser -->
                        <div v-for="(line, i) in recursiveContent.split('\n')" :key="i">
                           <!-- Simple manual rendering for headers to look nice -->
                           <h2 v-if="line.startsWith('# ')" class="md-h1">{{ line.substring(2) }}</h2>
                           <h3 v-else-if="line.startsWith('## ')" class="md-h2">{{ line.substring(3) }}</h3>
                           <p v-else-if="line.trim() !== ''">{{ line }}</p>
                           <br v-else />
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Delete Modal -->
    <div v-if="showDeleteConfirm" class="modal-overlay">
        <div class="modal glass-panel">
            <h2>⚠️ 删除确认</h2>
            <p>您想如何处理该节点的子节点？</p>
            <div class="modal-actions">
                <button @click="cancelDelete">取消</button>
                <button class="btn-warn" @click="confirmDelete(true)">全部删除 (级联)</button>
                <button class="btn-primary" @click="confirmDelete(false)">保留子节点 (上移)</button>
            </div>
        </div>
    </div>
  </div>
</template>

<style scoped>
.notebook-detail { padding: 20px; height: 100vh; display: flex; flex-direction: column; gap: 20px; max-width: 1600px; margin: 0 auto; }

.header { display: flex; justify-content: space-between; align-items: center; padding: 15px 25px; flex-shrink: 0; }
.header-left { display: flex; gap: 20px; align-items: center; }
.back-btn { background: none; border: 1px solid var(--border); width: 36px; height: 36px; border-radius: 50%; cursor: pointer; display: flex; align-items: center; justify-content: center; font-size: 1.2rem; }
.title-section h1 { margin: 0; font-size: 1.4rem; }
.title-section p { margin: 2px 0 0 0; color: var(--text-muted); font-size: 0.9rem; }

.view-switcher { display: flex; background: rgba(0,0,0,0.05); padding: 4px; border-radius: 10px; }
.view-switcher button { background: transparent; border: none; padding: 8px 16px; border-radius: 8px; cursor: pointer; color: var(--text-muted); font-weight: 500; transition: all 0.2s; }
.view-switcher button.active { background: white; color: var(--primary); box-shadow: 0 2px 8px rgba(0,0,0,0.05); }

.main-content { display: flex; gap: 20px; flex: 1; overflow: hidden; }

/* Left Pane */
.explorer-pane { flex: 4; display: flex; flex-direction: column; overflow: hidden; border-radius: 20px; position: relative; }
.tree-wrapper { padding: 20px; overflow-y: auto; }
.graph-wrapper { width: 100%; height: 100%; }

/* Navigation Styles */
.breadcrumbs { padding: 15px; border-bottom: 1px solid rgba(0,0,0,0.05); display: flex; flex-direction: column; gap: 10px; background: rgba(255,255,255,0.3); }
.nav-back-btn { background: none; border: none; color: var(--primary); font-weight: bold; cursor: pointer; text-align: left; padding: 0; }
.crumb-list { display: flex; gap: 5px; flex-wrap: wrap; font-size: 0.85rem; }
.crumb { cursor: pointer; color: var(--text-muted); }
.crumb::after { content: '/'; margin-left: 5px; opacity: 0.5; }
.crumb:last-child { color: var(--text-main); font-weight: bold; pointer-events: none; }
.crumb:last-child::after { content: ''; }

/* Drill List */
.drill-list { display: flex; flex-direction: column; gap: 10px; padding: 10px; }
.drill-item { 
    display: flex; align-items: center; gap: 10px; padding: 12px; 
    background: rgba(255,255,255,0.5); border-radius: 10px; cursor: pointer; transition: all 0.2s; 
    border: 1px solid transparent;
}
.drill-item:hover { background: white; transform: translateX(5px); }
.drill-item.active { border-color: var(--primary); background: rgba(0,122,255,0.05); }

.d-icon { font-size: 1.2rem; }
.d-info { flex: 1; }
.d-title { font-weight: 500; }
.d-meta { font-size: 0.8rem; color: var(--text-muted); }

.enter-btn { 
    background: transparent; border: 1px solid var(--border); 
    border-radius: 20px; padding: 4px 10px; font-size: 0.8rem; 
    cursor: pointer; color: var(--primary); transition: all 0.2s;
}
.enter-btn:hover { background: var(--primary); color: white; }

/* Right Pane */
.reader-pane { flex: 5; display: flex; flex-direction: column; overflow: hidden; border-radius: 20px; background: rgba(255,255,255,0.7); border-left: 1px solid rgba(255,255,255,0.5); }
.content-wrapper { display: flex; flex-direction: column; height: 100%; }
.reader-header { padding: 20px; border-bottom: 1px solid rgba(0,0,0,0.05); display: flex; justify-content: space-between; align-items: center; background: rgba(255,255,255,0.3); }
.reader-header h2 { margin: 0; font-size: 1.5rem; color: var(--primary); }
.badge { background: var(--primary); color: white; padding: 4px 10px; border-radius: 20px; font-size: 0.8rem; }
.reader-body { flex: 1; overflow-y: auto; padding: 30px; line-height: 1.8; color: var(--text-main); font-size: 1.05rem; }

.empty-reader { height: 100%; display: flex; flex-direction: column; align-items: center; justify-content: center; color: var(--text-muted); text-align: center; }
.empty-reader .icon { font-size: 3rem; margin-bottom: 10px; animation: bounce 2s infinite; }

.h-full { height: 100%; }
.loading, .loading-sm { text-align: center; padding: 20px; color: var(--text-muted); }

/* Markdown Styles (Simple) */
.md-h1 { font-size: 1.8rem; margin: 1.5rem 0 0.8rem 0; color: #333; font-weight: 700; border-bottom: 2px solid var(--primary); padding-bottom: 5px; }
.md-h2 { font-size: 1.4rem; margin: 1.2rem 0 0.6rem 0; color: #444; font-weight: 600; }

@keyframes bounce { 0%, 100% { transform: translateX(0); } 50% { transform: translateX(-10px); } }

/* Shared Modal Styles */
.modal-overlay { position: fixed; top: 0; left: 0; right: 0; bottom: 0; background: rgba(0,0,0,0.4); backdrop-filter: blur(5px); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal { width: 400px; padding: 2rem; display: flex; flex-direction: column; gap: 1.5rem; }
.modal-actions { display: flex; justify-content: flex-end; gap: 1rem; }
.btn-warn { background: #ff3b30; color: white; }
</style>
