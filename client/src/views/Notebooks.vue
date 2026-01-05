<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import NotebookService from '../api/notebook.js';
import Layout from '../components/Layout.vue'; // 导入Layout组件

const router = useRouter();
const notebooks = ref([]);
const showModal = ref(false);
const isEditing = ref(false);
const editingId = ref(null);

// Form Data
const formName = ref('');
const formDesc = ref('');

// Import State
const fileInput = ref(null);
const isImporting = ref(false);

onMounted(() => {
    loadNotebooks();
});

const loadNotebooks = async () => {
    try {
        const response = await NotebookService.getUserNotebooks(1); // 使用固定的userId
        notebooks.value = response.data;
    } catch (error) {
        console.error("加载笔记本失败", error);
        alert("加载失败，请检查服务是否运行");
    }
};

const openCreateModal = () => {
    isEditing.value = false;
    formName.value = '';
    formDesc.value = '';
    showModal.value = true;
};

const openEditModal = (nb) => {
    isEditing.value = true;
    editingId.value = nb.id;
    formName.value = nb.name;
    formDesc.value = nb.description;
    showModal.value = true;
};

const submitForm = async () => {
    if (!formName.value.trim()) return;

    try {
        if (isEditing.value) {
            await NotebookService.updateNotebook(editingId.value, {
                name: formName.value,
                description: formDesc.value
            });
            // alert("更新成功！"); // Too noisy
        } else {
            await NotebookService.createNotebook({
                name: formName.value,
                description: formDesc.value,
                userId: 1
            });
        }
        showModal.value = false;
        loadNotebooks();
    } catch (error) {
        console.error("提交失败", error);
        alert("操作失败：" + error.message);
    }
};

const deleteNotebook = async (id) => {
    if(!confirm("⚠️ 警告：确定要删除这个笔记本吗？\n所有内容都将永久丢失！")) return;
    try {
        await NotebookService.deleteNotebook(id);
        loadNotebooks();
    } catch (error) {
        console.error("删除失败", error);
        alert("删除失败");
    }
};

const triggerImport = () => {
    fileInput.value.click();
};

const handleImport = async (event) => {
    const file = event.target.files[0];
    if (!file) return;

    isImporting.value = true;
    try {
        await NotebookService.importMarkdown(file);
        alert("✅ 导入成功！");
        loadNotebooks();
    } catch (error) {
        console.error("导入失败", error);
        alert("导入失败，请检查文件格式。");
    } finally {
        isImporting.value = false;
        event.target.value = ''; 
    }
};

const openNotebook = (id) => {
    router.push(`/notebooks/${id}`);
};
</script>

<template>
  <Layout>  <!-- 使用Layout组件包装整个页面 -->
    <div class="notebooks-container">
      <div class="header glass-panel">
          <div>
              <h1>📚 我的知识笔记本</h1>
          </div>
          <div class="actions">
              <button class="btn-primary" @click="openCreateModal">
                  <span class="icon">+</span> 新建笔记本
              </button>
              <button class="btn-secondary" @click="triggerImport" :disabled="isImporting">
                  <span class="icon" v-if="!isImporting">📥</span>
                  <span class="icon spin" v-else>↻</span>
                  {{ isImporting ? '导入中...' : '导入 Markdown' }}
              </button>
              <input type="file" ref="fileInput" @change="handleImport" accept=".md" style="display: none" />
          </div>
      </div>

      <div v-if="notebooks.length === 0" class="empty-state glass-panel">
          <div class="empty-icon">📂</div>
          <h3>暂无笔记本</h3>
          <p>创建一个笔记本或导入 Markdown 文件来开始整理您的知识。</p>
          <button class="btn-primary" @click="openCreateModal">立即创建</button>
      </div>

      <div class="notebook-grid" v-else>
          <div v-for="nb in notebooks" :key="nb.id" class="notebook-card glass-panel" @click="openNotebook(nb.id)">
              <div class="card-content">
                  <div class="card-top">
                      <div class="icon-placeholder">📘</div>
                      <div class="card-actions">
                          <button class="action-btn edit" @click.stop="openEditModal(nb)">✏️</button>
                          <button class="action-btn delete" @click.stop="deleteNotebook(nb.id)">🗑️</button>
                      </div>
                  </div>
                  <h3>{{ nb.name }}</h3>
                  <p>{{ nb.description || '暂无描述' }}</p>
                  <div class="meta">
                      <span>📅 {{ new Date(nb.createdAt).toLocaleDateString() }}</span>
                      <span>🔗 {{ nb.nodesCount || 0 }} 节点</span> <!-- Optional if backend sends count -->
                  </div>
              </div>
          </div>
      </div>

      <!-- Create/Edit Modal -->
      <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
          <div class="modal glass-panel">
              <h2>{{ isEditing ? '✏️ 编辑笔记本' : '✨ 新建笔记本' }}</h2>
              <div class="form-group">
                  <label>名称</label>
                  <input v-model="formName" placeholder="例如：Java 基础学习" autofocus @keyup.enter="submitForm"/>
              </div>
              <div class="form-group">
                  <label>描述</label>
                  <input v-model="formDesc" placeholder="简要描述内容..." @keyup.enter="submitForm"/>
              </div>
              <div class="modal-actions">
                  <button class="btn-text" @click="showModal = false">取消</button>
                  <button class="btn-primary" @click="submitForm">{{ isEditing ? '保存修改' : '立即创建' }}</button>
              </div>
          </div>
      </div>
    </div>
  </Layout>  <!-- 结束Layout组件标签 -->
</template>

<style scoped>
.notebooks-container {
    padding: 2rem;
    max-width: 1200px;
    margin: 0 auto;
    min-height: 100vh;
}

.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 1.5rem 2rem;
    margin-bottom: 2rem;
}

.header h1 { margin: 0; font-size: 1.8rem; color: var(--primary); }

.actions { display: flex; gap: 1rem; }

.btn-secondary {
    background: white;
    color: var(--text-main);
    border: 1px solid var(--border);
}
.btn-secondary:hover { background: #f8f9fa; transform: translateY(-2px); }

.btn-text { background: none; border: none; color: var(--text-muted); }
.btn-text:hover { color: var(--text-main); }

/* Grid */
.notebook-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 1.5rem;
}

.notebook-card {
    position: relative;
    padding: 1.5rem;
    cursor: pointer;
    transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
    display: flex;
    flex-direction: column;
    height: 200px;
    border: 1px solid rgba(255,255,255,0.6);
}

.notebook-card:hover {
    transform: translateY(-8px);
    box-shadow: 0 15px 35px rgba(0,0,0,0.1);
    background: rgba(255, 255, 255, 0.95);
    border-color: var(--primary);
}

.card-top {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 1rem;
}

.icon-placeholder { font-size: 2.5rem; }

.card-actions {
    display: flex;
    gap: 5px;
    opacity: 0;
    transition: opacity 0.2s;
}

.notebook-card:hover .card-actions, .card-actions:focus-within {
    opacity: 1;
}

.action-btn {
    background: transparent;
    border: none;
    font-size: 1.1rem;
    padding: 5px;
    border-radius: 6px;
    cursor: pointer;
}
.action-btn:hover { background: rgba(0,0,0,0.05); }
.action-btn.delete:hover { background: rgba(255, 59, 48, 0.1); color: #ff3b30; }

.card-content h3 { margin: 0 0 0.5rem 0; font-size: 1.3rem; }
.card-content p {
    color: var(--text-muted);
    font-size: 0.95rem;
    flex-grow: 1;
    overflow: hidden;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    margin-bottom: 1rem;
}

.meta {
    margin-top: auto;
    font-size: 0.85rem;
    color: #999;
    display: flex;
    gap: 10px;
}

/* Empty State */
.empty-state {
    text-align: center;
    padding: 4rem;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 1rem;
}
.empty-icon { font-size: 4rem; opacity: 0.5; margin-bottom: 1rem; }

/* Modal */
.modal-overlay {
    position: fixed;
    top: 0; left: 0; right: 0; bottom: 0;
    background: rgba(0,0,0,0.4);
    backdrop-filter: blur(8px);
    display: flex;
    align-items: center;
    justify-content: center;
    z-index: 2000;
    animation: fadeIn 0.2s ease;
}

.modal {
    width: 450px;
    padding: 2.5rem;
    display: flex;
    flex-direction: column;
    gap: 1.5rem;
    animation: slideUp 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.form-group { display: flex; flex-direction: column; gap: 8px; }
.form-group label { font-size: 0.9rem; font-weight: 600; color: var(--text-main); }

.modal-actions { display: flex; justify-content: flex-end; gap: 1rem; margin-top: 10px; }

.spin { display: inline-block; animation: spin 1s linear infinite; }
@keyframes spin { 100% { transform: rotate(360deg); } }
@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }
@keyframes slideUp { from { transform: translateY(20px); opacity: 0; } to { transform: translateY(0); opacity: 1; } }
</style>