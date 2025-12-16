package com.knowledgegraph.server.controller;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.ZipUtil;
import com.knowledgegraph.server.entity.Node;
import com.knowledgegraph.server.mapper.NodeMapper;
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

    @PostMapping("/import")
    public String importFiles(@RequestParam("file") MultipartFile[] files) throws IOException {
        int count = 0;
        for (MultipartFile file : files) {
            String content = new String(file.getBytes(), StandardCharsets.UTF_8);
            String title = file.getOriginalFilename().replace(".md", "");

            // Simple check to avoid duplicates (should be improved)
            // Node existing = nodeMapper.findByTitle(title);

            Node node = new Node();
            node.setTitle(title);
            node.setContent(content);
            node.setType("Imported");
            node.setWeight(50);
            node.setProgress(0);

            nodeMapper.insert(node);
            count++;
        }
        return "Successfully imported " + count + " files.";
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportFiles() throws IOException {
        List<Node> nodes = nodeMapper.findAll();
        File tempDir = Files.createTempDirectory("kg_export").toFile();

        for (Node node : nodes) {
            File nodeFile = new File(tempDir, node.getTitle() + ".md");
            Files.write(nodeFile.toPath(), node.getContent().getBytes(StandardCharsets.UTF_8));
        }

        File zipFile = ZipUtil.zip(tempDir);
        byte[] zipContent = Files.readAllBytes(zipFile.toPath());

        // Cleanup
        IoUtil.close(null); // Hutool closes streams if passed
        // tempDir recursive delete suggested in prod

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"knowledge_graph.zip\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(zipContent);
    }
}
