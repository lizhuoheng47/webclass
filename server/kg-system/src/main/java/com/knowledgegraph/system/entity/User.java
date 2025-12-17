package com.knowledgegraph.system.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.Date;

@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String avatar;
    private Date createdAt;
}
