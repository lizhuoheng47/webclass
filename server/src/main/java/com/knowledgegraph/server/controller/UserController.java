package com.knowledgegraph.server.controller;

import com.knowledgegraph.server.dto.AuthDtos;
import com.knowledgegraph.server.entity.User;
import com.knowledgegraph.server.mapper.LinkMapper;
import com.knowledgegraph.server.mapper.NodeMapper;
import com.knowledgegraph.server.mapper.UserMapper;
import com.knowledgegraph.server.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NodeMapper nodeMapper;

    @Autowired
    private LinkMapper linkMapper;

    @Autowired
    private JwtUtil jwtUtil;

    // Helper to get user from token (In prod, use Spring Security Context)
    private User getUserFromToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Missing token");
        }
        String token = authHeader.substring(7);
        String username = jwtUtil.extractUsername(token);
        return userMapper.findByUsername(username);
    }

    @GetMapping("/me")
    public Map<String, Object> getMe(@RequestHeader("Authorization") String authHeader) {
        User user = getUserFromToken(authHeader);
        Map<String, Object> response = new HashMap<>();
        response.put("id", user.getId());
        response.put("username", user.getUsername());
        response.put("createdAt", user.getCreatedAt());
        // Use uploaded avatar or fallback to DiceBear
        if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
            response.put("avatar", user.getAvatar());
        } else {
            response.put("avatar", "https://api.dicebear.com/7.x/identicon/svg?seed=" + user.getUsername());
        }
        return response;
    }

    @PostMapping("/avatar")
    public Map<String, String> uploadAvatar(@RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> body) {
        User user = getUserFromToken(authHeader);
        String avatarUrl = body.get("avatarUrl"); // In real app, handle multipart file here
        // For this demo, we assume client sends a base64 string or we just store the
        // URL
        // To be consistent with the "Upload" feature requirement, let's assume we
        // receive a Base64 string from client

        user.setAvatar(avatarUrl);
        userMapper.update(user);

        Map<String, String> res = new HashMap<>();
        res.put("message", "Updated");
        return res;
    }

    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("nodes", nodeMapper.findAll().size()); // Optimization: add count methods to mappers
        stats.put("links", linkMapper.findAll().size());
        stats.put("users", userMapper.countUsers());
        return stats;
    }

    @PutMapping("/profile")
    public void updateProfile(@RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> body) {
        User user = getUserFromToken(authHeader);
        String newUsername = body.get("username");
        if (newUsername != null && !newUsername.isEmpty()) {
            user.setUsername(newUsername);
            userMapper.update(user);
        }
    }

    @PutMapping("/password")
    public void updatePassword(@RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> body) {
        User user = getUserFromToken(authHeader);
        String newPassword = body.get("password");
        if (newPassword != null && !newPassword.isEmpty()) {
            user.setPassword(newPassword); // Hash in prod
            userMapper.update(user);
        }
    }
}
