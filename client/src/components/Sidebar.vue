<script setup>
import { ref, watch } from 'vue';
import axios from 'axios';

const props = defineProps({
  node: Object
});

const isAiLoading = ref(false);
const aiResponse = ref('');
const userQuestion = ref('');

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
        aiResponse.value = "Error contacting AI service.";
    } finally {
        isAiLoading.value = false;
    }
};

// Reset chat when node changes
watch(() => props.node, () => {
    aiResponse.value = '';
    userQuestion.value = '';
});
</script>

<template>
  <div class="sidebar glass-panel">
    <div v-if="node" class="node-content">
        <h2>{{ node.title }}</h2>
        <div class="meta">
            <span class="tag">{{ node.type || 'Concept' }}</span>
        </div>
        <p class="desc">{{ node.content || 'No description available.' }}</p>
        
        <div class="divider"></div>
        
        <div class="ai-section">
            <h3>🤖 AI Copilot</h3>
            <div class="chat-box">
                <input v-model="userQuestion" placeholder="Ask AI about this node..." @keyup.enter="askAI" />
                <button class="btn-primary" @click="askAI" :disabled="isAiLoading">
                    {{ isAiLoading ? 'Thinking...' : 'Ask' }}
                </button>
            </div>
            <div v-if="aiResponse" class="ai-response markdown-body">
                {{ aiResponse }}
            </div>
        </div>
    </div>
    <div v-else class="empty-state">
        <p>Select a node to view details or ask AI.</p>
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

.desc { color: var(--text-main); margin-top: 20px; line-height: 1.6; }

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
