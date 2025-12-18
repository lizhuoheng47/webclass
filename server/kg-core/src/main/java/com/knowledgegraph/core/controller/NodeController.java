package com.knowledgegraph.core.controller;

import com.knowledgegraph.core.entity.Node;
import com.knowledgegraph.core.service.NodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nodes")
@CrossOrigin(origins = "http://localhost:5173")
public class NodeController {

    @Autowired
    private NodeService nodeService;

    @GetMapping("/notebook/{notebookId}")
    public List<Node> getNodesByNotebook(@PathVariable Long notebookId) {
        return nodeService.getNodesByNotebookId(notebookId);
    }

    @GetMapping("/{id}")
    public Node getNodeById(@PathVariable Long id) {
        return nodeService.getNodeById(id);
    }

    @PostMapping
    public Node createNode(@RequestBody Node node) {
        return nodeService.createNode(node);
    }

    @PutMapping("/{id}")
    public Node updateNode(@PathVariable Long id, @RequestBody Node node) {
        node.setId(id);
        return nodeService.updateNode(node);
    }

    @DeleteMapping("/{id}")
    public void deleteNode(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean deleteChildren) {
        nodeService.deleteNode(id, deleteChildren);
    }
}
