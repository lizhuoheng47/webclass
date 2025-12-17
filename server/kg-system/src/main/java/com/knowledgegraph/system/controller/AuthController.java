package com.knowledgegraph.system.controller;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.IdUtil;
import com.knowledgegraph.system.dto.AuthDtos;
import com.knowledgegraph.system.entity.User;
import com.knowledgegraph.system.mapper.UserMapper;
import com.knowledgegraph.framework.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    // Simple in-memory cache for captcha (Use Redis in production)
    private static final Map<String, String> CAPTCHA_STORE = new ConcurrentHashMap<>();

    @GetMapping("/captcha")
    public AuthDtos.CaptchaResponse getCaptcha() {
        LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(200, 100);
        String code = lineCaptcha.getCode();
        String uuid = IdUtil.simpleUUID();

        CAPTCHA_STORE.put(uuid, code);

        AuthDtos.CaptchaResponse response = new AuthDtos.CaptchaResponse();
        response.setUuid(uuid);
        response.setImageBase64(lineCaptcha.getImageBase64Data());
        System.out.println("Generated Captcha: " + code); // Debug logging
        return response;
    }

    @PostMapping("/login")
    public AuthDtos.AuthResponse login(@RequestBody AuthDtos.LoginRequest request) {
        validateCaptcha(request.getCaptchaKey(), request.getCaptchaCode());

        User user = userMapper.findByUsername(request.getUsername());
        AuthDtos.AuthResponse response = new AuthDtos.AuthResponse();

        if (user != null && user.getPassword().equals(request.getPassword())) { // Password should be hashed in
                                                                                // production
            String token = jwtUtil.generateToken(user.getUsername());
            response.setToken(token);
            response.setMessage("Login successful");
        } else {
            throw new RuntimeException("Invalid credentials");
        }
        return response;
    }

    @PostMapping("/register")
    public AuthDtos.AuthResponse register(@RequestBody AuthDtos.RegisterRequest request) {
        validateCaptcha(request.getCaptchaKey(), request.getCaptchaCode());

        if (userMapper.findByUsername(request.getUsername()) != null) {
            throw new RuntimeException("User already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword()); // Hash this in production!
        userMapper.insert(user);

        String token = jwtUtil.generateToken(user.getUsername());
        AuthDtos.AuthResponse response = new AuthDtos.AuthResponse();
        response.setToken(token);
        response.setMessage("Registration successful");
        return response;
    }

    @PostMapping("/forgot-password")
    public Map<String, String> forgotPassword(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        // Mock Token Generation
        String resetToken = IdUtil.simpleUUID().substring(0, 6).toUpperCase();
        // In prod, save this token to Redis with expiration
        CAPTCHA_STORE.put("RESET_" + username, resetToken);

        Map<String, String> res = new HashMap<>();
        res.put("token", resetToken);
        return res;
    }

    @PostMapping("/reset-password")
    public void resetPassword(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String token = body.get("token");
        String newPassword = body.get("newPassword");

        String storedToken = CAPTCHA_STORE.get("RESET_" + username);
        if (storedToken == null || !storedToken.equals(token)) {
            throw new RuntimeException("Invalid or expired token");
        }

        User user = userMapper.findByUsername(username);
        user.setPassword(newPassword);
        userMapper.update(user);

        CAPTCHA_STORE.remove("RESET_" + username);
    }

    private void validateCaptcha(String key, String code) {
        if (key == null || code == null) {
            throw new RuntimeException("Captcha required");
        }
        String storedCode = CAPTCHA_STORE.get(key);
        if (storedCode == null) {
            throw new RuntimeException("Captcha expired");
        }
        if (!storedCode.equalsIgnoreCase(code.trim())) {
            throw new RuntimeException("Invalid captcha");
        }
        CAPTCHA_STORE.remove(key); // One-time use
    }
}
