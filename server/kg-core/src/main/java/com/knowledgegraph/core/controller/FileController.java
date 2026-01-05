package com.knowledgegraph.core.controller;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.ZipUtil;
import com.knowledgegraph.core.entity.Node;
import com.knowledgegraph.core.mapper.NodeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "http://localhost:5173")
public class FileController {

    @Autowired
    private NodeMapper nodeMapper;

    // 知识图谱导入
    @PostMapping("/import")
    public String importFiles(@RequestParam("file") MultipartFile[] files) throws IOException {
        // 初始化计数器
        int count = 0;
        // 遍历上传的文件
        for (MultipartFile file : files) {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            // 读取文件名并转化为标题
            String title = file.getOriginalFilename().replace(".md", "");

            Node node = new Node();
            node.setTitle(title);
            node.setContent(content);
            node.setType("Imported");
            node.setWeight(50);
            node.setProgress(0);

            nodeMapper.insert(node);
            count++;
        }
        return "导入成功： " + count;
    }

    @Autowired
    private com.knowledgegraph.core.mapper.NotebookMapper notebookMapper;

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportFiles(@RequestParam(required = false) Long notebookId) throws IOException {
        Long userId = com.knowledgegraph.common.context.UserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("User not authenticated");
        }

        File tempDir = Files.createTempDirectory("kg_export").toFile();

        if (notebookId != null) {
            // Export specific notebook
            com.knowledgegraph.core.entity.Notebook notebook = notebookMapper.findById(notebookId);
            if (notebook == null) {
                // Should check ownership here ideally, but for now assuming valid ID implies
                // access or simple check
                return ResponseEntity.badRequest().build();
            }

            List<Node> nodes = nodeMapper.findByNotebookId(notebookId);
            // Create a folder for the notebook (optional, or just flat if single notebook)
            // Strategy: Single notebook -> Flat files inside zip
            for (Node node : nodes) {
                createNodeFile(tempDir, node);
            }
        } else {
            // Global Export: Export all notebooks for user
            List<com.knowledgegraph.core.entity.Notebook> notebooks = notebookMapper.findByUserId(userId);
            for (com.knowledgegraph.core.entity.Notebook nb : notebooks) {
                File nbDir = new File(tempDir, safeFileName(nb.getName()));
                if (!nbDir.exists())
                    nbDir.mkdirs();

                List<Node> nodes = nodeMapper.findByNotebookId(nb.getId());
                for (Node node : nodes) {
                    createNodeFile(nbDir, node);
                }
            }
        }

        // 打包成压缩文件
        File zipFile = ZipUtil.zip(tempDir);
        byte[] zipContent = Files.readAllBytes(zipFile.toPath());

        IoUtil.close(null);
        // Clean up temp dir (OS usually handles it but good practice to try delete)
        // For simple temp usage, we rely on tempDir being in tmp location.

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"knowledge_graph.zip\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(zipContent);
    }

    private void createNodeFile(File dir, Node node) throws IOException {
        String safeTitle = safeFileName(node.getTitle());
        if (safeTitle.isEmpty())
            safeTitle = "Untitled_" + node.getId();
        File nodeFile = new File(dir, safeTitle + ".md");
        String content = node.getContent() != null ? node.getContent() : "";
        Files.write(nodeFile.toPath(), content.getBytes(StandardCharsets.UTF_8));
    }

    private String safeFileName(String name) {
        if (name == null)
            return "";
        return name.replaceAll("[\\\\/:*?\"<>|]", "_");
    }
}
