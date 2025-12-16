package com.knowledgegraph.server.controller;

import com.knowledgegraph.server.entity.Node;
import com.knowledgegraph.server.service.PathfindingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/graph")
@CrossOrigin(origins = "http://localhost:5173")
public class PathfindingController {

    @Autowired
    private PathfindingService pathfindingService;

    @GetMapping("/path")
    public List<Node> findPath(@RequestParam Long startId, @RequestParam Long endId) {
        return pathfindingService.findPath(startId, endId);
    }
}
