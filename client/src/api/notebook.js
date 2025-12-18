import axios from 'axios';

const API_URL = '/api/notebooks';

export default {
    // 获取用户笔记本列表
    getUserNotebooks(userId) {
        return axios.get(`${API_URL}?userId=${userId}`);
    },

    // 创建笔记本
    createNotebook(notebook) {
        return axios.post(API_URL, notebook);
    },

    // 更新笔记本
    updateNotebook(id, notebook) {
        return axios.put(`${API_URL}/${id}`, notebook);
    },

    // 删除笔记本
    deleteNotebook(id) {
        return axios.delete(`${API_URL}/${id}`);
    },

    // 导入 Markdown
    importMarkdown(file, userId) {
        const formData = new FormData();
        formData.append('file', file);
        formData.append('userId', userId);

        return axios.post(`${API_URL}/import`, formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        });
    },

    // 获取笔记本下的所有节点
    getNotebookNodes(notebookId) {
        return axios.get(`/api/nodes/notebook/${notebookId}`);
    },

    // 获取单个笔记本详情
    getNotebook(id) {
        return axios.get(`${API_URL}/${id}`);
    },

    // 删除节点
    deleteNode(nodeId, deleteChildren) {
        return axios.delete(`${API_URL}/nodes/${nodeId}?deleteChildren=${deleteChildren}`);
    },

    // Graph & Content
    getNotebookGraph(notebookId) {
        return axios.get(`/api/graph/notebook/${notebookId}`);
    },

    getRecursiveContent(nodeId) {
        return axios.get(`/api/graph/node/${nodeId}/recursive-content`);
    }
};
