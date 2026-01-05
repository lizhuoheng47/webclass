package com.knowledgegraph.system.controller;

import com.knowledgegraph.common.util.SecurityUtil;
import com.knowledgegraph.system.entity.User;
import com.knowledgegraph.system.mapper.UserMapper;
import com.knowledgegraph.common.util.JwtUtil;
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
    private JwtUtil jwtUtil;

    // Helper to get user from token (In prod, use Spring Security Context)
    private User getUserFromToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("缺少Token");
        }
        String token = authHeader.substring(7);
        String username = jwtUtil.exName(token);
        return userMapper.findByUsername(username);
    }

    @GetMapping("/me")
    // 通过"Authorization" 头获取JWT令牌，并返回当前用户信息
    public Map<String, Object> getMe(@RequestHeader("Authorization") String authHeader) {
        User user = getUserFromToken(authHeader);
        Map<String, Object> response = new HashMap<>();
        response.put("id", user.getId());
        response.put("username", user.getUsername());
        response.put("createdAt", user.getCreatedAt());
        // 给用户分配头像
        if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
            response.put("avatar", user.getAvatar());
        } else {
            response.put("avatar", "https://api.dicebear.com/7.x/identicon/svg?seed=" + user.getUsername());
        }
        return response;
    }

    @PostMapping("/avatar")
    // 获取JWT令牌来验证用户身份
    public Map<String, String> uploadAvatar(@RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> body) {
        User user = getUserFromToken(authHeader);
        String avatarUrl = body.get("avatarUrl");
        user.setAvatar(avatarUrl);
        userMapper.update(user);

        Map<String, String> res = new HashMap<>();
        res.put("message", "Updated");
        return res;
    }

    @PutMapping("/profile")
    public void updateUser(@RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> body) {
        User user = getUserFromToken(authHeader);
        String newUsername = body.get("username");
        if (newUsername != null && !newUsername.isEmpty()) {
            user.setUsername(newUsername);
            userMapper.update(user);
        }
    }

    @PutMapping("/password")
//    public void updatePassword(@RequestHeader("Authorization") String authHeader,
//            @RequestBody Map<String, String> body) {
//        User user = getUserFromToken(authHeader);
//        String newPas = body.get("password");
//        if (newPas != null && !newPas.isEmpty()) {
//            user.setPassword(newPas); // Hash in prod
//            userMapper.update(user);
//        }
//    }
    public void updatePassword(@RequestHeader("Authorization") String authHeader,
                               @RequestBody Map<String, String> body) {
        User user = getUserFromToken(authHeader);
        String newPas = body.get("password");
        if (newPas != null && !newPas.isEmpty()) {
            // 使用SecurityUtil工具类加密密码
            String hashedPassword = SecurityUtil.hashPassword(newPas);
            user.setPassword(hashedPassword);
            userMapper.update(user);
        }
    }
}
