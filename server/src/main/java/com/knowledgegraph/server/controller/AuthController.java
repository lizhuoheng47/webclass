package com.knowledgegraph.server.controller;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.IdUtil;
import com.knowledgegraph.server.dto.AuthDtos;
import com.knowledgegraph.server.entity.User;
import com.knowledgegraph.server.mapper.UserMapper;
import com.knowledgegraph.server.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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

    private void validateCaptcha(String key, String code) {
        if (key == null || code == null) {
            throw new RuntimeException("Captcha required");
        }
        String storedCode = CAPTCHA_STORE.get(key);
        if (storedCode == null) {
            throw new RuntimeException("Captcha expired");
        }
        if (!storedCode.equalsIgnoreCase(code)) {
            throw new RuntimeException("Invalid captcha");
        }
        CAPTCHA_STORE.remove(key); // One-time use
    }
}
