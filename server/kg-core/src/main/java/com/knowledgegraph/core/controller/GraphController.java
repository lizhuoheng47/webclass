package com.knowledgegraph.core.controller;

import com.knowledgegraph.core.entity.Link;
import com.knowledgegraph.core.entity.Node;
import com.knowledgegraph.core.entity.Notebook;
import com.knowledgegraph.core.mapper.LinkMapper;
import com.knowledgegraph.core.mapper.NodeMapper;
import com.knowledgegraph.core.mapper.NotebookMapper;
import com.knowledgegraph.core.service.NodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/graph")
@CrossOrigin(origins = "http://localhost:5173")
public class GraphController {

    @Autowired
    private NodeMapper nodeMapper;

    @Autowired
    private LinkMapper linkMapper;

    @Autowired
    private NotebookMapper notebookMapper;

    @Autowired
    private NodeService nodeService;

    // Global Graph Data: Notebooks (Roots) ONLY
    @GetMapping("/data")
    public Map<String, Object> getGraphData() {
        // 1. Fetch Data
        List<Notebook> notebooks = notebookMapper.findByUserId(1L); // TODO: Real User
        // We do NOT fetch content nodes for the global view to keep it clean.
        // The user wants to see only Notebooks as nodes.

        List<Map<String, Object>> graphNodes = new ArrayList<>();
        List<Map<String, Object>> graphLinks = new ArrayList<>();

        // 2. Add Notebooks as Nodes
        for (Notebook nb : notebooks) {
            Map<String, Object> n = new HashMap<>();
            n.put("id", "nb_" + nb.getId());
            n.put("title", nb.getName());
            n.put("content", nb.getDescription());
            n.put("type", "notebook"); // Special type
            n.put("weight", 30); // Larger visual weight
            n.put("rawId", nb.getId());
            graphNodes.add(n);
        }

        // 3. (Optional) If we had links BETWEEN notebooks (e.g. cross-references), we
        // would add them here.
        // For now, it's a constellation of notebooks.

        Map<String, Object> data = new HashMap<>();
        data.put("nodes", graphNodes);
        data.put("links", graphLinks); // Empty links for now unless we add notebook-to-notebook links later
        return data;
    }

    // Notebook Scoped Graph Data
    @GetMapping("/notebook/{notebookId}")
    public Map<String, Object> getNotebookGraphData(@PathVariable Long notebookId) {
        // 1. Fetch Notebook Info
        Notebook notebook = notebookMapper.findById(notebookId);

        List<Node> nodes = nodeMapper.findByNotebookId(notebookId);
        List<Link> links = linkMapper.findByNotebookId(notebookId);

        List<Map<String, Object>> graphNodes = new ArrayList<>();
        List<Map<String, Object>> graphLinks = new ArrayList<>();

        // 2. Add Notebook Node (The Anchor)
        if (notebook != null) {
            Map<String, Object> nbNode = new HashMap<>();
            nbNode.put("id", "nb_" + notebook.getId());
            nbNode.put("title", notebook.getName());
            nbNode.put("content", notebook.getDescription());
            nbNode.put("type", "notebook");
            nbNode.put("weight", 20); // Central weight
            nbNode.put("rawId", notebook.getId());
            graphNodes.add(nbNode);
        }

        for (Node node : nodes) {
            Map<String, Object> n = new HashMap<>();
            n.put("id", String.valueOf(node.getId()));
            n.put("title", node.getTitle());
            n.put("content", node.getContent());
            n.put("type", "node");
            n.put("weight", 5);
            n.put("rawId", node.getId());
            graphNodes.add(n);

            // Structure Link: Parent -> Child
            if (node.getParentId() != null) {
                Map<String, Object> l = new HashMap<>();
                l.put("source", String.valueOf(node.getParentId()));
                l.put("target", String.valueOf(node.getId()));
                l.put("type", "structure");
                graphLinks.add(l);
            } else {
                // It's a Root Node -> Link to Notebook
                Map<String, Object> l = new HashMap<>();
                l.put("source", "nb_" + notebookId);
                l.put("target", String.valueOf(node.getId()));
                l.put("type", "structure");
                graphLinks.add(l);
            }
        }

        for (Link link : links) {
            Map<String, Object> l = new HashMap<>();
            l.put("source", String.valueOf(link.getSourceId()));
            l.put("target", String.valueOf(link.getTargetId()));
            l.put("type", "relation");
            graphLinks.add(l);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("nodes", graphNodes);
        data.put("links", graphLinks);
        return data;
    }

    // Recursive Content Endpoint
    @GetMapping("/node/{nodeId}/recursive-content")
    public Map<String, String> getRecursiveContent(@PathVariable Long nodeId) {
        String content = nodeService.getRecursiveContent(nodeId);
        Map<String, String> res = new HashMap<>();
        res.put("content", content);
        return res;
    }
}
