package com.knowledgegraph.server.controller;

import com.knowledgegraph.server.entity.Link;
import com.knowledgegraph.server.mapper.LinkMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/links")
@CrossOrigin(origins = "http://localhost:5173")
public class LinkController {

    @Autowired
    private LinkMapper linkMapper;

    @PostMapping
    public void createLink(@RequestBody Link link) {
        // Simple validation to prevent self-loops or duplicates if needed
        if (link.getSourceId().equals(link.getTargetId())) {
            throw new RuntimeException("Cannot link node to itself");
        }
        linkMapper.insert(link);
    }

    @DeleteMapping("/{id}")
    public void deleteLink(@PathVariable Long id) {
        linkMapper.deleteById(id);
    }
}
