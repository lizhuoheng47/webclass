package com.knowledgegraph.server.dto;

import lombok.Data;

public class AIDtos {
    @Data
    public static class AskRequest {
        private String question;
        private String context; // Node title
        private String content; // Node content
    }

    @Data
    public static class AskResponse {
        private String answer;
    }
}
