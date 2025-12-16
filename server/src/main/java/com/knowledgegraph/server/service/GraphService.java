package com.knowledgegraph.server.service;

import com.knowledgegraph.server.dto.GraphData;
import com.knowledgegraph.server.mapper.LinkMapper;
import com.knowledgegraph.server.mapper.NodeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GraphService {

    @Autowired
    private NodeMapper nodeMapper;

    @Autowired
    private LinkMapper linkMapper;

    // @org.springframework.cache.annotation.Cacheable("graphData") - Disabled for
    // dev updates
    public GraphData getGraphData() {
        return GraphData.builder()
                .nodes(nodeMapper.findAll())
                .links(linkMapper.findAll())
                .build();
    }
}
