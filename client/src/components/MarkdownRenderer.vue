<script setup>
import { computed } from 'vue';
import { marked } from 'marked';

const props = defineProps({
  content: {
    type: String,
    default: ''
  },
  tag: {
    type: String,
    default: 'div'
  },
  inline: {
    type: Boolean,
    default: false
  }
});

const renderedContent = computed(() => {
  if (!props.content) return '';
  if (props.inline) {
    return marked.parseInline(props.content);
  }
  return marked.parse(props.content);
});
</script>

<template>
  <component :is="tag" class="markdown-body" :class="{ 'markdown-inline': inline }" v-html="renderedContent"></component>
</template>

<style scoped>
.markdown-body {
  line-height: 1.6;
  font-size: 1rem;
  color: var(--text-main);
  overflow-wrap: break-word;
}

/* Headers */
:deep(h1), :deep(h2), :deep(h3), :deep(h4), :deep(h5), :deep(h6) {
  margin-top: 1.5em;
  margin-bottom: 0.8em;
  font-weight: 600;
  color: var(--text-main);
}

:deep(h1) { font-size: 1.8em; border-bottom: 1px solid var(--border); padding-bottom: 0.3em; }
:deep(h2) { font-size: 1.5em; border-bottom: 1px solid var(--border); padding-bottom: 0.3em; }
:deep(h3) { font-size: 1.25em; }

/* Paragraphs & Lists */
:deep(p) { margin-bottom: 1em; }
:deep(ul), :deep(ol) { padding-left: 2em; margin-bottom: 1em; }
:deep(li) { margin-bottom: 0.3em; }

/* Links */
:deep(a) { color: var(--primary); text-decoration: none; }
:deep(a:hover) { text-decoration: underline; }

/* Code Blocks */
:deep(pre) {
  background-color: #f6f8fa;
  border-radius: 6px;
  padding: 16px;
  overflow: auto;
  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace;
  font-size: 0.9em;
  margin-bottom: 1em;
}
:deep(code) {
  font-family: 'SFMono-Regular', Consolas, 'Liberation Mono', Menlo, monospace;
  background-color: rgba(175, 184, 193, 0.2);
  padding: 0.2em 0.4em;
  border-radius: 4px;
  font-size: 0.85em;
}
:deep(pre code) {
  background-color: transparent;
  padding: 0;
}

/* Tables */
:deep(table) {
  border-spacing: 0;
  border-collapse: collapse;
  width: 100%;
  margin-bottom: 1em;
  overflow: auto;
}

:deep(th), :deep(td) {
  padding: 8px 12px;
  border: 1px solid #d0d7de;
}

:deep(th) {
  background-color: #f6f8fa;
  font-weight: 600;
  text-align: left;
}

:deep(tr:nth-child(even)) {
  background-color: #fff;
}
:deep(tr:nth-child(odd)) {
  background-color: #fff; /* or lighter gray if desired */
}

/* Blockquotes */
:deep(blockquote) {
  margin: 0 0 1em 0;
  padding: 0 1em;
  color: #57606a;
  border-left: 0.25em solid #d0d7de;
}

/* Images */
:deep(img) {
  max-width: 100%;
  border-radius: 4px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}
</style>
