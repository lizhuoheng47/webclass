package com.knowledgegraph.server.dto;

import com.knowledgegraph.server.entity.Link;
import com.knowledgegraph.server.entity.Node;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class GraphData {
    private List<Node> nodes;
    private List<Link> links;
}
