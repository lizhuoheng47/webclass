package com.knowledgegraph.core.service.impl;

import com.knowledgegraph.core.entity.Node;
import com.knowledgegraph.core.entity.Notebook;
import com.knowledgegraph.core.mapper.NodeMapper;
import com.knowledgegraph.core.mapper.NotebookMapper;
import com.knowledgegraph.core.service.NodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NodeServiceImpl implements NodeService {

    @Autowired
    private NodeMapper nodeMapper;
    
    @Autowired
    private NotebookMapper notebookMapper;

    @Override
    public Node createNode(Node node) {
        if (node.getCreatedAt() == null) {
            node.setCreatedAt(LocalDateTime.now());
        }
        node.setUpdatedAt(LocalDateTime.now());
        nodeMapper.insert(node);
        
        // 更新笔记本的 updatedAt 时间戳
        Notebook notebook = notebookMapper.findById(node.getNotebookId());
        if (notebook != null) {
            notebook.setUpdatedAt(LocalDateTime.now());
            notebookMapper.update(notebook);
        }
        
        return node;
    }

    @Override
    public Node updateNode(Node node) {
        node.setUpdatedAt(LocalDateTime.now());
        nodeMapper.update(node);
        
        // 更新笔记本的 updatedAt 时间戳
        Notebook notebook = notebookMapper.findById(node.getNotebookId());
        if (notebook != null) {
            notebook.setUpdatedAt(LocalDateTime.now());
            notebookMapper.update(notebook);
        }
        
        return nodeMapper.findById(node.getId());
    }

    @Override
    public Node getNodeById(Long id) {
        return nodeMapper.findById(id);
    }

    @Override
    public List<Node> getNodesByNotebookId(Long notebookId) {
        return nodeMapper.findByNotebookId(notebookId);
    }

    @Override
    @Transactional
    public void deleteNode(Long nodeId, boolean deleteChildren) {
        Node node = nodeMapper.findById(nodeId);
        if (node == null)
            return;

        List<Node> children = nodeMapper.findByParentId(nodeId);

        if (deleteChildren) {
            // Recursive delete
            for (Node child : children) {
                deleteNode(child.getId(), true);
            }
        } else {
            // Re-parent children
            for (Node child : children) {
                child.setParentId(node.getParentId());
                // Optional: Reduce level if we are effectively moving them up?
                // Logic says: "Total replace previous mother position".
                // If Parent was level 2, Child was level 3. Parent deleted. Child moves to
                // Parent's Parent (Level 1).
                // So Child should become Level 2.
                if (child.getLevel() != null && child.getLevel() > 1) {
                    child.setLevel(child.getLevel() - 1);
                }
                nodeMapper.update(child);
            }
        }
        nodeMapper.deleteById(nodeId);
    }

    @Override
    public String getRecursiveContent(Long nodeId) {
        Node node = nodeMapper.findById(nodeId);
        if (node == null)
            return "";

        StringBuilder sb = new StringBuilder();
        collectContentRecursive(node, sb);
        return sb.toString();
    }

    private void collectContentRecursive(Node node, StringBuilder sb) {
        // Add current node's content
        if (node.getTitle() != null) {
            sb.append("# ").append(node.getTitle()).append("\n\n");
        }
        if (node.getContent() != null && !node.getContent().isBlank()) {
            sb.append(node.getContent()).append("\n\n");
        }

        // Find children
        List<Node> children = nodeMapper.findByParentId(node.getId());
        for (Node child : children) {
            collectContentRecursive(child, sb);
        }
    }
}
