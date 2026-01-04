package com.knowledgegraph.core.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Notebook {
    private Long id;
    private String name;
    private String description;
    private Long userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer nodesCount;
}
