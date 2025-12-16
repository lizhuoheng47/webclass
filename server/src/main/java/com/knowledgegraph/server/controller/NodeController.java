package com.knowledgegraph.server.controller;

import com.knowledgegraph.server.entity.Node;
import com.knowledgegraph.server.mapper.NodeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nodes")
@CrossOrigin(origins = "http://localhost:5173")
public class NodeController {

    @Autowired
    private NodeMapper nodeMapper;

    @GetMapping
    public List<Node> getAllNodes() {
        return nodeMapper.findAll();
    }

    @GetMapping("/{id}")
    public Node getNodeById(@PathVariable Long id) {
        return nodeMapper.findById(id);
    }

    @PostMapping
    public void createNode(@RequestBody Node node) {
        nodeMapper.insert(node);
    }

    @PutMapping("/{id}")
    public void updateNode(@PathVariable Long id, @RequestBody Node node) {
        System.out.println("Updating Node ID: " + id);
        System.out.println("Title: " + node.getTitle());
        System.out.println("ContentLength: " + (node.getContent() != null ? node.getContent().length() : "null"));
        node.setId(id);
        int rows = nodeMapper.update(node);
        System.out.println("Rows updated: " + rows);
    }

    @DeleteMapping("/{id}")
    public void deleteNode(@PathVariable Long id) {
        nodeMapper.deleteById(id);
    }
}
