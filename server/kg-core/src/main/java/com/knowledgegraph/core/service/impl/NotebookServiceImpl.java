package com.knowledgegraph.core.service.impl;

import com.knowledgegraph.core.entity.Node;
import com.knowledgegraph.core.entity.Notebook;
import com.knowledgegraph.core.mapper.NodeMapper;
import com.knowledgegraph.core.mapper.NotebookMapper;
import com.knowledgegraph.core.service.NotebookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NotebookServiceImpl implements NotebookService {

    @Autowired
    private NotebookMapper notebookMapper;

    @Autowired
    private NodeMapper nodeMapper;

    @Override
    public Notebook createNotebook(String name, String description, Long userId) {
        Notebook notebook = new Notebook();
        notebook.setName(name);
        notebook.setDescription(description);
        notebook.setUserId(userId);
        notebook.setCreatedAt(LocalDateTime.now());
        notebook.setUpdatedAt(LocalDateTime.now());
        notebookMapper.insert(notebook);
        return notebook;
    }

    @Override
    public void deleteNotebook(Long id) {
        // First delete all nodes in this notebook
        List<Node> nodes = nodeMapper.findByNotebookId(id);
        for (Node node : nodes) {
            nodeMapper.deleteById(node.getId());
        }
        notebookMapper.deleteById(id);
    }

    @Override
    public Notebook updateNotebook(Notebook notebook) {
        notebook.setUpdatedAt(LocalDateTime.now());
        notebookMapper.update(notebook);
        return notebook;
    }

    @Override
    public Notebook getNotebookById(Long id) {
        return notebookMapper.findById(id);
    }

    @Override
    public List<Notebook> getUserNotebooks(Long userId) {
        return notebookMapper.findByUserId(userId);
    }

    @Override
    @Transactional
    public Notebook importMarkdown(MultipartFile file, Long userId) {
        String filename = file.getOriginalFilename();
        if (filename != null && filename.endsWith(".md")) {
            filename = filename.substring(0, filename.length() - 3);
        }

        Notebook notebook = createNotebook(filename, "Imported from Markdown", userId);

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            Map<Integer, Long> activeParentByLevel = new HashMap<>();
            Node activeNode = null;
            StringBuilder contentBuffer = new StringBuilder();

            while ((line = reader.readLine()) != null) {
                int level = countHeaderLevel(line);

                if (level > 0) {
                    // Save content of previous node if exists
                    if (activeNode != null) {
                        activeNode.setContent(contentBuffer.toString().trim());
                        nodeMapper.update(activeNode);
                        contentBuffer.setLength(0); // Clear buffer
                    }

                    // Create new node
                    String title = line.substring(level).trim(); // Remove #s
                    Node newNode = new Node();
                    newNode.setTitle(title);
                    newNode.setNotebookId(notebook.getId());
                    newNode.setLevel(level);
                    newNode.setType("markdown");

                    // Determine parent
                    // Parent is the active node at level - 1
                    if (level > 1) {
                        Long parentId = activeParentByLevel.get(level - 1);
                        newNode.setParentId(parentId);
                    }

                    // Insert immediately to get ID
                    nodeMapper.insert(newNode);

                    // Update state
                    activeParentByLevel.put(level, newNode.getId());
                    // Clear deeper levels to prevent wrong parenting
                    activeParentByLevel.keySet().removeIf(k -> k > level);

                    activeNode = newNode;
                } else {
                    // Accumulate content
                    contentBuffer.append(line).append("\n");
                }
            }

            // Save content of last node
            if (activeNode != null && contentBuffer.length() > 0) {
                activeNode.setContent(contentBuffer.toString().trim());
                nodeMapper.update(activeNode);
            }

        } catch (IOException e) {
            throw new RuntimeException("Failed to read markdown file", e);
        }
        
        // 更新笔记本的 updatedAt 时间戳
        notebook.setUpdatedAt(LocalDateTime.now());
        notebookMapper.update(notebook);

        return notebook;
    }

    private int countHeaderLevel(String line) {
        line = line.trim();
        if (!line.startsWith("#"))
            return 0;

        int count = 0;
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) == '#') {
                count++;
            } else {
                break;
            }
        }
        // Ensure space after #
        if (line.length() > count && line.charAt(count) == ' ') {
            return count;
        }
        return 0; // Not a valid header
    }
}
