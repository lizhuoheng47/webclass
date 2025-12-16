package com.knowledgegraph.server.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Link {
    private Long id;
    private Long sourceId;
    private Long targetId;
    private String relationType;
    private LocalDateTime createdAt;
}
