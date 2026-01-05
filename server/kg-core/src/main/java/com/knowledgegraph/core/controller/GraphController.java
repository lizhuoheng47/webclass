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
import com.knowledgegraph.common.context.UserContext;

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

    // 全局图数据：仅笔记本（根节点）
    @GetMapping("/data")
    public Map<String, Object> getGraphData() {
        // 1. 获取数据
        Long userId = UserContext.getUserId();
        // 如果没有用户ID（未登录），返回空数据或抛出异常
        if (userId == null) {
            return new HashMap<>();
        }
        List<Notebook> notebooks = notebookMapper.findByUserId(userId);
        List<Map<String, Object>> graphNodes = new ArrayList<>();
        List<Map<String, Object>> graphLinks = new ArrayList<>();

        // 2. 添加笔记本作为节点
        for (Notebook nb : notebooks) {
            Map<String, Object> n = new HashMap<>();
            n.put("id", "nb_" + nb.getId());
            n.put("title", nb.getName());
            n.put("content", nb.getDescription());
            n.put("type", "notebook");
            n.put("weight", 30); // 更大的视觉权重
            n.put("rawId", nb.getId());
            graphNodes.add(n);
        }

        // 3. (可选) 如果笔记本之间有链接（例如交叉引用），我们会在这里添加。
        // 目前，这是一个笔记本的星座。

        Map<String, Object> data = new HashMap<>();
        data.put("nodes", graphNodes);
        data.put("links", graphLinks); // 目前为空，除非我们稍后添加笔记本到笔记本的链接
        return data;
    }

    // 笔记本范围的图数据
    @GetMapping("/notebook/{notebookId}")
    public Map<String, Object> getNotebookGraphData(@PathVariable Long notebookId) {
        // 1. 获取笔记本信息
        Notebook notebook = notebookMapper.findById(notebookId);

        List<Node> nodes = nodeMapper.findByNotebookId(notebookId);
        List<Link> links = linkMapper.findByNotebookId(notebookId);

        List<Map<String, Object>> graphNodes = new ArrayList<>();
        List<Map<String, Object>> graphLinks = new ArrayList<>();

        // 2. 添加笔记本节点（锚点）
        if (notebook != null) {
            Map<String, Object> nbNode = new HashMap<>();
            nbNode.put("id", "nb_" + notebook.getId());
            nbNode.put("title", notebook.getName());
            nbNode.put("content", notebook.getDescription());
            nbNode.put("type", "notebook");
            nbNode.put("weight", 20); // 中心权重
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

            // 结构链接：父节点 -> 子节点
            if (node.getParentId() != null) {
                Map<String, Object> l = new HashMap<>();
                l.put("source", String.valueOf(node.getParentId()));
                l.put("target", String.valueOf(node.getId()));
                l.put("type", "structure");
                graphLinks.add(l);
            } else {
                // 这是一个根节点 -> 链接到笔记本
                Map<String, Object> l = new HashMap<>();
                l.put("source", "nb_" + notebookId);
                l.put("target", String.valueOf(node.getId()));
                l.put("type", "structure");
                graphLinks.add(l);
            }
        }

        for (Link link : links) {
            Map<String, Object> l = new HashMap<>();
            l.put("id", link.getId());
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
