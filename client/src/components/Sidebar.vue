<script setup>
import { ref, watch } from 'vue';
import axios from 'axios';

const props = defineProps({
  node: Object
});

const emit = defineEmits(['nodeUpdated']);

const isAiLoading = ref(false);
const aiResponse = ref('');
const userQuestion = ref('');

const isEditing = ref(false);
const editForm = ref({ title: '', content: '' });

const startEdit = () => {
    editForm.value = { ...props.node };
    isEditing.value = true;
};

const cancelEdit = () => {
    isEditing.value = false;
};

const saveEdit = async () => {
    try {
        await axios.put(`/api/nodes/${props.node.id}`, editForm.value);
        emit('nodeUpdated', editForm.value); // Optimistic or trigger fetch
        isEditing.value = false;
        alert('保存成功');
    } catch (e) {
        alert('保存失败');
    }
};

const askAI = async () => {
    if (!userQuestion.value) return;
    
    isAiLoading.value = true;
    aiResponse.value = '';
    
    try {
        const res = await axios.post('/api/ai/ask', {
            question: userQuestion.value,
            context: props.node.title,
            content: props.node.content
        });
        aiResponse.value = res.data.answer;
    } catch (e) {
        aiResponse.value = "无法连接到 AI 服务。";
    } finally {
        isAiLoading.value = false;
    }
};

// Reset chat and edit mode when node changes
watch(() => props.node, () => {
    aiResponse.value = '';
    userQuestion.value = '';
    isEditing.value = false;
});
</script>

<template>
  <div class="sidebar glass-panel">
    <div v-if="node" class="node-content">
        <div v-if="!isEditing">
            <div class="header-row">
                <h2>{{ node.title }}</h2>
                <button class="icon-btn-sm" @click="startEdit" title="编辑">✏️</button>
            </div>
            <div class="meta">
                <span class="tag">{{ node.type || '概念' }}</span>
            </div>
            <p class="desc">{{ node.content || '暂无描述。' }}</p>
        </div>
        
        <div v-else class="edit-mode">
            <h3>编辑节点</h3>
            <div class="form-group">
                <label>标题</label>
                <input v-model="editForm.title" />
            </div>
            <div class="form-group">
                <label>内容</label>
                <textarea v-model="editForm.content" rows="10"></textarea>
            </div>
            <div class="actions">
                <button class="btn-primary" @click="saveEdit">保存</button>
                <button class="icon-btn" @click="cancelEdit">取消</button>
            </div>
        </div>
        
        <div class="divider"></div>
        
        <div class="ai-section">
            <h3>🤖 AI 智能助手</h3>
            <div class="chat-box">
                <input v-model="userQuestion" placeholder="关于此节点向 AI 提问..." @keyup.enter="askAI" />
                <button class="btn-primary" @click="askAI" :disabled="isAiLoading">
                    {{ isAiLoading ? '思考中...' : '提问' }}
                </button>
            </div>
            <div v-if="aiResponse" class="ai-response markdown-body">
                {{ aiResponse }}
            </div>
        </div>
    </div>
    <div v-else class="empty-state">
        <p>选择一个节点以查看详情或向 AI 提问。</p>
    </div>
  </div>
</template>

<style scoped>
.sidebar {
  position: absolute;
  right: 20px;
  top: 20px;
  bottom: 20px;
  width: 350px;
  padding: 24px;
  display: flex;
  flex-direction: column;
  transition: transform 0.3s ease;
  z-index: 10;
}

.node-content h2 { margin-top: 0; color: var(--primary); }

.tag {
    font-size: 12px;
    background: rgba(255,255,255,0.1);
    padding: 4px 8px;
    border-radius: 4px;
    color: var(--text-muted);
}

.desc { color: var(--text-main); margin-top: 20px; line-height: 1.6; white-space: pre-wrap; }

.header-row { display: flex; justify-content: space-between; align-items: center; }
.icon-btn-sm { background: none; border: none; cursor: pointer; font-size: 1.2rem; padding: 5px; border-radius: 4px; transition: background 0.2s; }
.icon-btn-sm:hover { background: rgba(0,0,0,0.1); }

/* Edit Mode Styles */
.edit-mode { display: flex; flex-direction: column; gap: 15px; }
.edit-mode textarea { width: 100%; padding: 10px; border-radius: 8px; border: 1px solid var(--border); background: rgba(255,255,255,0.5); font-family: inherit; resize: vertical; }
.edit-mode textarea:focus { outline: none; border-color: var(--primary); background: white; }
.actions { display: flex; gap: 10px; justify-content: flex-end; }

.divider { height: 1px; background: var(--border); margin: 24px 0; }

.ai-section { display: flex; flex-direction: column; gap: 12px; flex: 1; }

.chat-box { display: flex; gap: 8px; }

.ai-response {
    background: rgba(0,0,0,0.3);
    padding: 12px;
    border-radius: 8px;
    font-size: 14px;
    white-space: pre-wrap;
    max-height: 300px;
    overflow-y: auto;
    border-left: 3px solid var(--secondary);
}

.empty-state {
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: var(--text-muted);
}
</style>
