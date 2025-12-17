package com.knowledgegraph.core.dto;

import com.knowledgegraph.core.entity.Link;
import com.knowledgegraph.core.entity.Node;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class GraphData {
    private List<Node> nodes;
    private List<Link> links;
}
