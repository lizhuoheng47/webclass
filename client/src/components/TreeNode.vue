<script setup>
import { ref } from 'vue';

const props = defineProps({
  node: Object,
  level: Number
});

const emit = defineEmits(['delete', 'click']);

const isExpanded = ref(true);

const toggle = () => {
    isExpanded.value = !isExpanded.value;
};

const handleDelete = () => {
    emit('delete', props.node);
};
</script>

<template>
  <div class="tree-node" :style="{ marginLeft: '20px' }">
    <div class="node-content glass-panel" 
         :class="{ 'has-children': node.children && node.children.length > 0 }"
         @click="$emit('click', node)"
    >
        <div class="expand-icon" @click="toggle" v-if="node.children && node.children.length > 0">
            {{ isExpanded ? '▼' : '▶' }}
        </div>
        <div class="expand-placeholder" v-else></div>
        
        <div class="node-icon">📄</div>
        <div class="info">
            <span class="title">{{ node.title }}</span>
            <span class="preview" v-if="node.content">{{ node.content.substring(0, 30) }}...</span>
        </div>
        
        <button class="delete-btn" @click="handleDelete">🗑️</button>
    </div>

    <div class="children" v-if="isExpanded && node.children && node.children.length > 0">
        <TreeNode 
            v-for="child in node.children" 
            :key="child.id" 
            :node="child" 
            :level="level + 1"
            @delete="$emit('delete', $event)"
            @click="$emit('click', $event)"
        />
    </div>
  </div>
</template>

<style scoped>
.tree-node {
    margin-top: 10px;
    position: relative;
}

.tree-node::before {
    content: '';
    position: absolute;
    top: -10px;
    left: -12px;
    width: 1px;
    height: 100%;
    background: rgba(0,0,0,0.1);
}

.tree-node:last-child::before {
    height: 30px;
}

.node-content {
    display: flex;
    align-items: center;
    padding: 10px 15px;
    background: rgba(255, 255, 255, 0.6);
    border: 1px solid rgba(255,255,255,0.4);
    border-radius: 8px;
    transition: all 0.2s;
    width: fit-content;
    min-width: 300px;
}

.node-content:hover {
    background: white;
    transform: translateX(5px);
    box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

.expand-icon {
    cursor: pointer;
    width: 20px;
    font-size: 0.8rem;
    color: #666;
    user-select: none;
}

.expand-placeholder {
    width: 20px;
}

.node-icon {
    font-size: 1.2rem;
    margin-right: 10px;
}

.info {
    flex-grow: 1;
    display: flex;
    flex-direction: column;
}

.title {
    font-weight: 500;
    color: var(--text-main);
}

.preview {
    font-size: 0.8rem;
    color: var(--text-muted);
}

.delete-btn {
    opacity: 0;
    background: none;
    border: none;
    cursor: pointer;
    transition: opacity 0.2s;
    padding: 5px;
}

.node-content:hover .delete-btn {
    opacity: 1;
}

.delete-btn:hover {
    opacity: 1;
    background: rgba(255, 0, 0, 0.1);
    border-radius: 4px;
}
</style>
