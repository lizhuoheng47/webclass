package com.knowledgegraph.server.controller;

import com.knowledgegraph.server.dto.AIDtos;
import com.knowledgegraph.server.dto.GraphData;
import com.knowledgegraph.server.service.AIService;
import com.knowledgegraph.server.service.GraphService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class GraphController {

    @Autowired
    private GraphService graphService;

    @Autowired
    private AIService aiService;

    @GetMapping("/graph/data")
    public GraphData getGraphData() {
        GraphData data = graphService.getGraphData();
        if (data.getNodes() != null && !data.getNodes().isEmpty()) {
            System.out.println("GraphData nodes count: " + data.getNodes().size());
            System.out.println("First node content: " + data.getNodes().get(0).getContent());
            // Check specifically for ID 3 if relevant, or just debug generally
            data.getNodes().forEach(n -> {
                if ("Spring Boot".equals(n.getTitle()) || n.getId() == 3L) {
                    System.out.println("Node " + n.getId() + " (" + n.getTitle() + ") Content: " + n.getContent());
                }
            });
        }
        return data;
    }

    @PostMapping("/ai/ask")
    public AIDtos.AskResponse askAI(@RequestBody AIDtos.AskRequest request) {
        return aiService.ask(request);
    }
}
