package com.knowledgegraph.core.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Node {
    private Long id;
    private String title;
    private String content;
    private String type;
    private Integer weight;
    private Integer progress;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Hierarchy fields
    private Long notebookId;
    private Long parentId;
    private Integer level;
    private Integer ordering;
}
