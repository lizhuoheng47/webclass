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

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportFiles() throws IOException {
        // 获取所有节点
        List<Node> nodes = nodeMapper.findAll();
        File tempDir = Files.createTempDirectory("kg_export").toFile();

        // 遍历所有节点
        for (Node node : nodes) {
            File nodeFile = new File(tempDir, node.getTitle() + ".md");
            Files.write(nodeFile.toPath(), node.getContent().getBytes(StandardCharsets.UTF_8));
        }
        // 打包成压缩文件
        File zipFile = ZipUtil.zip(tempDir);
        byte[] zipContent = Files.readAllBytes(zipFile.toPath());

        IoUtil.close(null);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"knowledge_graph.zip\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(zipContent);
    }
}
