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
        return graphService.getGraphData();
    }

    @PostMapping("/ai/ask")
    public AIDtos.AskResponse askAI(@RequestBody AIDtos.AskRequest request) {
        return aiService.ask(request);
    }
}
