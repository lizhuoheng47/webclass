<script setup>
import { ref, onMounted, computed, watch } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';
import NotebookService from '../api/notebook.js';
import GraphView from '../components/GraphView.vue';
import Sidebar from '../components/Sidebar.vue';
import Layout from '../components/Layout.vue';
import MarkdownRenderer from '../components/MarkdownRenderer.vue';

const router = useRouter();
const graphData = ref({ nodes: [], links: [] });
const selectedNode = ref(null);
const fileInput = ref(null);
const chartRef = ref(null);

// Notebook Drill-down State
const currentNotebookId = ref(null);
const currentNotebookTitle = ref('');

// Watch for notebook entry (if passed via props or route, though we are doing in-page now)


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

// Link Creation State
const linkCreationMode = ref(false);
const linkDeletionMode = ref(false);
const linkSourceNode = ref(null);

const fetchData = async () => {
    try {
        let url = '/api/graph/data';
        if (currentNotebookId.value) {
            url = `/api/graph/notebook/${currentNotebookId.value}`;
        }
        
        const res = await axios.get(url);
        graphData.value = res.data;
        
        // Clear selection when switching views to avoid stale drawer
        // selectedNode.value = null; // Keep selection if possible, or clear if deleted
    } catch (e) {
        console.error("Failed to fetch data");
    }
};

const enterNotebook = (notebookId, title) => {
    currentNotebookId.value = notebookId;
    currentNotebookTitle.value = title;
    fetchData();
};

const exitNotebook = () => {
    currentNotebookId.value = null;
    currentNotebookTitle.value = '';
    fetchData();
};



const triggerImport = () => fileInput.value.click();



const handleFileUpload = async (event) => {
    const files = event.target.files;
    if (!files.length) return;
    
    // Use NotebookService for consistent import logic
    // Currently only supporting single file import correctly via service or loop if needed
    for (let i = 0; i < files.length; i++) {
        try {
            await NotebookService.importMarkdown(files[i]);
        } catch (e) {
            console.error('Import failed for file', files[i].name, e);
            alert(`导入失败: ${files[i].name}`);
        }
    }
    
    alert('导入操作完成');
    fetchData();
    event.target.value = ''; // Reset input
};

const triggerExport = async () => {
    try {
        let url = '/api/files/export';
        if (currentNotebookId.value) {
            url += `?notebookId=${currentNotebookId.value}`;
        }
        
        const response = await axios.get(url, {
            responseType: 'blob'
        });
        
        // Create blob link to download
        const href = URL.createObjectURL(response.data);
        
        // create "a" HTML element with href to file & click
        const link = document.createElement('a');
        link.href = href;
        link.setAttribute('download', 'knowledge_graph.zip'); // or extract filename from header
        document.body.appendChild(link);
        link.click();
        
        // clean up "a" element & remove ObjectURL
        document.body.removeChild(link);
        URL.revokeObjectURL(href);
        
        alert('导出成功');
    } catch (e) {
        console.error('Export failed', e);
        alert('导出失败: ' + (e.response?.data?.message || e.message));
    }
};

// Direct data pass-through since Time Travel is removed
const displayData = computed(() => graphData.value);

const handleNodeClick = async (node) => {
    // 连线模式处理
    if (linkCreationMode.value) {
        if (!linkSourceNode.value) {
            linkSourceNode.value = node;
            // 提示用户选择终点
            alert(`已选择起点: ${node.title}，请点击另一个节点作为终点`);
        } else {
            if (linkSourceNode.value.id === node.id) {
                alert('不能连接同一个节点');
                return;
            }
            try {
                await axios.post('/api/links', {
                    sourceId: linkSourceNode.value.rawId,
                    targetId: node.rawId,
                    notebookId: currentNotebookId.value || 0 // 如果在全局则可能为0
                });
                alert('连接创建成功！');
                linkCreationMode.value = false;
                linkSourceNode.value = null;
                fetchData();
            } catch (e) {
                alert('连线失败: ' + (e.response?.data?.message || e.message));
            }
        }
        return;
    }

    // 普通点击：选择节点查看详情
    selectedNode.value = node;
};

const handleLinkClick = async (link) => {
    // 连线模式下不处理连线点击
    if (linkCreationMode.value || !linkDeletionMode.value) return;

    if (confirm('确定要删除这条连线吗？')) {
        try {
            await axios.delete(`/api/links/${link.id}`);
            alert('连线删除成功');
            fetchData();
        } catch (e) {
             console.error(e); // Debug
            alert('删除失败: ' + (e.response?.data?.message || e.message));
        }
    }
};

const showAddNodeModal = ref(false);
const newNodeForm = ref({ title: '', content: '' });
const editingNodeId = ref(null);

const openAddModal = () => {
    editingNodeId.value = null;
    newNodeForm.value = { title: '', content: '' };
    showAddNodeModal.value = true;
};

const openEditModal = () => {
    if (!selectedNode.value) return;
    // Prefer rawId (DB ID) over id (Graph ID), though they might be same for nodes
    editingNodeId.value = selectedNode.value.rawId || selectedNode.value.id;
    newNodeForm.value = { 
        title: selectedNode.value.title, 
        content: selectedNode.value.content 
    };
    showAddNodeModal.value = true;
};

// Create or Update Notebook/Node
const saveNode = async () => {
    if (!newNodeForm.value.title) return alert('标题不能为空');
    try {
        if (editingNodeId.value) {
            // Update Mode
            if (selectedNode.value.type === 'notebook') {
                alert('暂不支持在图谱中直接编辑笔记本信息'); 
                // Future: Implement PUT /api/notebooks
                return;
            }
            
            const res = await axios.put(`/api/nodes/${editingNodeId.value}`, {
                title: newNodeForm.value.title,
                content: newNodeForm.value.content,
                notebookId: currentNotebookId.value,
                id: editingNodeId.value
            });
            
            // Update local selection
            selectedNode.value = { ...selectedNode.value, ...res.data };
            alert('更新成功！');
        } else {
            // Create Mode
            if (currentNotebookId.value) {
                // Context: Inside a notebook -> Create a Node
                await axios.post('/api/nodes', {
                    title: newNodeForm.value.title,
                    content: newNodeForm.value.content,
                    notebookId: currentNotebookId.value,
                });
                alert('节点创建成功！');
            } else {
                // Context: Root -> Create a Notebook
                await axios.post('/api/notebooks', {
                    name: newNodeForm.value.title,
                    description: newNodeForm.value.content,
                }); 
                alert('笔记本创建成功！');
            }
        }
        
        showAddNodeModal.value = false;
        newNodeForm.value = { title: '', content: '' };
        fetchData(); // Reload unified graph
    } catch (e) {
        alert('操作失败: ' + (e.response?.data?.message || e.message));
    }
};

// Delete Logic
const showDeleteConfirm = ref(false);

const requestDelete = () => {
    if (!selectedNode.value) return;
    showDeleteConfirm.value = true;
};

const confirmDelete = async (deleteChildren) => {
    if (!selectedNode.value) return;
    try {
        // 根据节点类型选择不同的删除API
        if (selectedNode.value.type === 'notebook') {
            // 如果是根节点（notebook），使用notebook删除API
            await NotebookService.deleteNotebook(selectedNode.value.rawId);
        } else {
            // 如果是普通节点，使用节点删除API
            await NotebookService.deleteNode(selectedNode.value.id, deleteChildren);
        }
        showDeleteConfirm.value = false;
        selectedNode.value = null; // Close drawer
        alert('删除成功');
        fetchData();
    } catch (error) {
        console.error(error);
        alert('删除失败');
    }
};

const handleNodeUpdate = (updatedNode) => {
    selectedNode.value = { ...selectedNode.value, ...updatedNode };
    fetchData();
};

// AI Assistant Logic
const aiQuestion = ref('');
const aiAnswer = ref('');
const isAiLoading = ref(false);

watch(selectedNode, () => {
    aiQuestion.value = '';
    aiAnswer.value = '';
    isAiLoading.value = false;
});

const askAI = async () => {
    if (!aiQuestion.value) return;
    
    isAiLoading.value = true;
    aiAnswer.value = '';
    
    try {
        const res = await axios.post('/api/ai/ask', {
            question: aiQuestion.value,
            context: selectedNode.value.title,
            content: selectedNode.value.content || ''
        });
        aiAnswer.value = res.data.answer;
    } catch (e) {
        aiAnswer.value = "无法连接到 AI 服务或是服务出错: " + (e.message || '未知错误');
    } finally {
        isAiLoading.value = false;
    }
};

onMounted(fetchData);
</script>

<template>
  <Layout>
    <div class="graph-page-container">
        <!-- Toolbar (Floating) -->
            <!-- Toolbar (Floating) -->
        <div class="glass-panel toolbar-floating">
            <!-- Back Button for Notebook View -->
            <button v-if="currentNotebookId" class="icon-btn highlight" @click="exitNotebook">
                🔙 返回全局
            </button>
            <span v-if="currentNotebookId" class="context-title">{{ currentNotebookTitle }}</span>
            <div v-if="currentNotebookId" class="divider"></div>

            <div class="search-box">
                <input v-model="searchQuery" :placeholder="currentNotebookId ? '在当前笔记本中搜索...' : '🔍 搜索笔记本...'" class="search-input"/>
                <div v-if="searchQuery" class="search-results glass-panel">
                     <div v-for="node in searchResults" :key="node.id" class="result-item" @click="handleSearchSelect(node)">
                         {{ node.title }}
                     </div>
                     <div v-if="searchResults.length === 0" class="result-item empty">无结果</div>
                </div>
            </div>
            
            <div class="divider"></div>
            
            <div class="toolbar-group">
                <button class="icon-btn" @click="linkCreationMode = !linkCreationMode; linkDeletionMode = false; linkSourceNode = null" :class="{active: linkCreationMode}">
                    🔗 连线
                </button>
                <button class="icon-btn" @click="linkDeletionMode = !linkDeletionMode; linkCreationMode = false" :class="{active: linkDeletionMode}">
                    ✂️ 删除连线
                </button>
                <button class="icon-btn" @click="openAddModal">➕ 添加</button>
                <button class="icon-btn" @click="triggerImport">📥 导入</button>
                <input type="file" ref="fileInput" multiple accept=".md" style="display:none" @change="handleFileUpload" />
                <button class="icon-btn" @click="triggerExport">📤 导出</button>
            </div>
        </div>

        <!-- Time Travel Slider Removed -->

        <main class="graph-area">
            <GraphView 
                ref="chartRef" 
                :graphData="displayData" 
                :isRadial="!!currentNotebookId"
                @nodeClick="handleNodeClick" 
                @linkClick="handleLinkClick"
            />
        </main>

        <!-- Right Drawer (Sidebar)+滚动 -->
        <div class="drawer glass-panel" :class="{ open: !!selectedNode }">
            <div class="drawer-inner" v-if="selectedNode">
                <div class="drawer-header">
                    <MarkdownRenderer tag="h2" :content="selectedNode.title" inline />
                    <div style="display:flex; gap:10px; align-items:center;">
                        <button v-if="selectedNode.type !== 'notebook'" class="icon-btn" @click="openEditModal" title="编辑">✏️</button>
                        <button class="close-btn" @click="selectedNode = null">×</button>
                    </div>
                </div>
                <div class="drawer-content">
                    <div class="meta-section">
                        <span class="tag" v-if="selectedNode.type === 'notebook'">📓 笔记本</span>
                        <span class="tag" v-else>📄 知识节点</span>
                    </div>

                    <!-- Markdown Content -->
                    <div class="description-container">
                        <MarkdownRenderer :content="selectedNode.content || '暂无描述'" />
                    </div>

                    <!-- Actions Area -->
                    <div class="actions-area">
                        <!-- Enter Button for Notebooks (Modified to stay in page) -->
                        <div class="actions" v-if="selectedNode.type === 'notebook' && !currentNotebookId">
                            <button class="btn-primary full-width" @click="enterNotebook(selectedNode.rawId, selectedNode.title)">
                                进入笔记本 ➡️
                            </button>
                        </div>

                        <!-- Delete Button (New) -->
                        <div class="actions">
                            <button class="btn-danger full-width" @click="requestDelete">
                                🗑️ 删除节点
                            </button>
                        </div>
                    </div>

                    <!-- AI Assistant -->
                    <div class="ai-section">
                        <h4>🤖 AI 智能助手</h4>
                        <div class="ai-input-group">
                            <input 
                                v-model="aiQuestion" 
                                placeholder="对此节点向 AI 提问..." 
                                @keyup.enter="askAI"
                                :disabled="isAiLoading"
                                class="ai-input"
                            />
                            <button class="btn-primary ask-btn" @click="askAI" :disabled="isAiLoading">
                                {{ isAiLoading ? '...' : '提问' }}
                            </button>
                        </div>
                        <div v-if="aiAnswer" class="ai-response">
                            {{ aiAnswer }}
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- Add Node Modal -->
        <div v-if="showAddNodeModal" class="modal-overlay" @click.self="showAddNodeModal = false">
            <div class="modal-content glass-panel">
                <h3>{{ editingNodeId ? '编辑节点' : (currentNotebookId ? '新建知识节点' : '新建笔记本 (根节点)') }}</h3>
                <div class="form-group">
                    <label>名称</label>
                    <input v-model="newNodeForm.title" placeholder="节点名称" class="modal-input" />
                </div>
                <div class="form-group">
                    <label>内容</label>
                    <textarea v-model="newNodeForm.content" placeholder="支持 Markdown 格式..." rows="5" class="modal-textarea"></textarea>
                </div>
                <div class="modal-actions">
                    <button class="btn-primary" @click="saveNode">{{ editingNodeId ? '保存' : '创建' }}</button>
                    <button class="icon-btn" @click="showAddNodeModal = false">取消</button>
                </div>
            </div>
        </div>

        <!-- Delete Confirm Modal -->
        <div v-if="showDeleteConfirm" class="modal-overlay">
            <div class="modal-content glass-panel">
                <h2>⚠️ 删除确认</h2>
                <p>您确定要删除该节点吗？</p>
                <div class="modal-actions">
                    <button class="icon-btn" @click="showDeleteConfirm = false">取消</button>
                    <button class="btn-danger" @click="confirmDelete(true)">确认删除</button>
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
.toolbar-group:hover{
  color: #124feb;
}
.divider { width: 1px; height: 20px; background: var(--border); }
.icon-btn { background: transparent; border: 1px solid var(--border); color: var(--text-muted); padding: 5px 12px; border-radius: 6px; cursor: pointer; transition: all 0.2s; font-size: 0.9rem; }
.icon-btn:hover { border-color: var(--primary); color: #124feb; }
.icon-btn.active { background: var(--primary); color: black; border-color: var(--primary); }

.graph-area { width: 100%; height: 100%; }
.time-slider { position: absolute; bottom: 30px; left: 50%; transform: translateX(-50%); width: 400px; padding: 15px; display: flex; gap: 15px; align-items: center; z-index: 20; }
.time-slider input { width: 100%; }

.modal-overlay { position: fixed; top: 0; left: 0; width: 100vw; height: 100vh; background: rgba(0,0,0,0.3); z-index: 100; display: flex; align-items: center; justify-content: center; backdrop-filter: blur(5px); }
.modal-content { width: 400px; padding: 30px; display: flex; flex-direction: column; gap: 15px; }
.modal-content textarea { width: 100%; padding: 10px; border-radius: 10px; border: 1px solid rgba(0,0,0,0.1); background: rgba(255,255,255,0.5); resize: vertical; font-family: inherit; }
.modal-content textarea:focus { background: white; border-color: var(--primary); outline: none; }
.modal-actions { display: flex; gap: 10px; justify-content: flex-end; margin-top: 10px; }

/* Drawer Styles */
/* 抽屉样式 - 核心滚动优化 */
.drawer {
  position: absolute;
  top: 20px;
  right: 20px;
  bottom: 20px;
  width: 380px;
  transform: translateX(120%);
  transition: transform 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  z-index: 100;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
}
.drawer.open { transform: translateX(0); }

/* 抽屉内部容器 - 关键：设置flex布局和滚动 */
.drawer-inner {
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 0 20px; /* 统一内边距，避免margin导致滚动问题 */
}

/* 抽屉头部 */
.drawer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 0 15px;
  border-bottom: 1px solid #f0f0f0;
  flex-shrink: 0; /* 不收缩 */
}
.drawer-header h2 {
  margin: 0;
  font-size: 1.4rem;
  color: #333;
}
.close-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #999;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: background 0.2s;
}
.close-btn:hover {
  background: #f5f5f5;
  color: #666;
}

/* 抽屉内容 - 核心：可滚动区域 */
.drawer-content {
  flex: 1; /* 占满剩余高度 */
  overflow-y: auto; /* 垂直滚动 */
  padding: 20px 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
  scrollbar-width: thin; /* 细滚动条 */
  scrollbar-color: #ddd #f5f5f5;
}

/* 自定义滚动条样式（webkit） */
.drawer-content::-webkit-scrollbar {
  width: 6px;
}
.drawer-content::-webkit-scrollbar-track {
  background: #f5f5f5;
  border-radius: 3px;
}
.drawer-content::-webkit-scrollbar-thumb {
  background: #ddd;
  border-radius: 3px;
}
.drawer-content::-webkit-scrollbar-thumb:hover {
  background: #bbb;
}

/* 元信息区域 */
.meta-section { display: flex; gap: 10px; flex-shrink: 0; }
.tag {
  background: #e6f7ff;
  color: #1890ff;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 0.8rem;
  flex-shrink: 0;
}

/* 描述区域 - 确保内容可滚动 */
.description-container {
  line-height: 1.6;
  color: #333;
  flex-shrink: 1;
}
/* 按钮区域 - 间距+居中 */
.actions-area {
  display: flex;
  flex-direction: column;
  gap: 15px; /* 按钮之间的间距 */
  align-items: center; /* 水平居中 */
  padding: 10px 0;
}
.actions {
  width: 100%; /* 按钮容器占满宽度 */
}

.full-width {
  width: 90%; /* 按钮宽度略窄，视觉更居中 */
  padding: 12px;
  font-size: 1rem;
  border-radius: 8px;
  text-align: center;
  border: none;
  cursor: pointer;
  transition: opacity 0.2s;
  margin: 0 auto; /* 按钮本身居中 */
}
/* 主按钮样式（进入笔记本） */
.btn-primary {
  background: var(--primary);
  color: white;
}
.btn-primary:hover {
  opacity: 0.9;
  transform: translateY(-1px);
}

/* 危险按钮样式（删除节点）- 鼠标移上去变红 */
.btn-danger {
  border: 1px solid rgba(255, 71, 87, 0.5);
  color: #ff4757;
  border: #eca1a1 solid 1px;
  background: white;
}
.btn-danger:hover {
  background: rgba(245, 169, 166, 0.75); /* 鼠标hover后的亮红色 */
  transform: translateY(-1px); /* 轻微上浮，增强交互 */
}
.ai-input-group {
  display: flex;
  gap: 5px; /* 保留5px间距 */
  flex-shrink: 0;
}
.ai-input {
  padding: 10px 12px;
  border: 1px solid #e0e0e0; /* 恢复边框 */
  border-radius: 8px; /* 恢复圆角 */
  flex: 1;
  background: rgba(255,255,255,0.8);
}
.ask-btn {
  white-space: nowrap;
  padding: 10px 18px; /* 手动设置上下内边距，和输入框高度对齐 */
  border: none;
  border-radius: 8px; /* 恢复圆角 */
  background: var(--primary);
  color: white;
}
</style>
