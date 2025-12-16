package com.knowledgegraph.server.service;

import com.knowledgegraph.server.entity.Link;
import com.knowledgegraph.server.entity.Node;
import com.knowledgegraph.server.mapper.LinkMapper;
import com.knowledgegraph.server.mapper.NodeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PathfindingService {

    @Autowired
    private NodeMapper nodeMapper;

    @Autowired
    private LinkMapper linkMapper;

    public List<Node> findPath(Long startId, Long endId) {
        List<Link> allLinks = linkMapper.findAll();
        Map<Long, List<Long>> adjacencyList = new HashMap<>();

        // Build Graph
        for (Link link : allLinks) {
            adjacencyList.computeIfAbsent(link.getSourceId(), k -> new ArrayList<>()).add(link.getTargetId());
            // Assuming directed graph for now, uncomment for undirected:
            // adjacencyList.computeIfAbsent(link.getTargetId(), k -> new
            // ArrayList<>()).add(link.getSourceId());
        }

        // BFS
        Queue<Long> queue = new LinkedList<>();
        queue.add(startId);

        Map<Long, Long> parentMap = new HashMap<>(); // To reconstruct path
        Set<Long> visited = new HashSet<>();
        visited.add(startId);

        boolean found = false;

        while (!queue.isEmpty()) {
            Long current = queue.poll();
            if (current.equals(endId)) {
                found = true;
                break;
            }

            List<Long> neighbors = adjacencyList.getOrDefault(current, Collections.emptyList());
            for (Long neighbor : neighbors) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parentMap.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }

        if (!found) {
            return Collections.emptyList();
        }

        // Reconstruct path
        List<Long> pathIds = new LinkedList<>();
        Long curr = endId;
        while (curr != null) {
            pathIds.add(0, curr);
            curr = parentMap.get(curr);
        }

        // Fetch Node objects (Optimization: Fetch only needed nodes)
        // For simplicity, we fetch from a map of all nodes, but in prod, fetch by ID
        // list
        List<Node> allNodes = nodeMapper.findAll();
        Map<Long, Node> nodeMap = allNodes.stream().collect(Collectors.toMap(Node::getId, node -> node));

        return pathIds.stream().map(nodeMap::get).collect(Collectors.toList());
    }
}
