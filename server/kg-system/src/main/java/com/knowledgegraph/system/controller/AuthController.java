package com.knowledgegraph.system.controller;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.util.IdUtil;
import com.knowledgegraph.common.util.SecurityUtil;
import com.knowledgegraph.system.dto.AuthDtos;
import com.knowledgegraph.system.entity.User;
import com.knowledgegraph.system.mapper.UserMapper;
import com.knowledgegraph.common.util.JwtUtil;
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
    private static final Map<String, String> CAPTCHA_STORE = new ConcurrentHashMap<>();

    @GetMapping("/captcha")
    // 验证码生成
    public AuthDtos.CaptchaResponse getCaptcha() {
        LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(200, 100);
        String code = lineCaptcha.getCode();
        String uuid = IdUtil.simpleUUID();

        CAPTCHA_STORE.put(uuid, code);

        AuthDtos.CaptchaResponse response = new AuthDtos.CaptchaResponse();
        response.setUuid(uuid);
        response.setImageBase64(lineCaptcha.getImageBase64Data());
        // System.out.println("验证码: " + code);
        return response;
    }

    @PostMapping("/login")
    public AuthDtos.AuthResponse login(@RequestBody AuthDtos.LoginRequest request) {
//        // 验证验证码
//        validateCaptcha(request.getCaptchaKey(), request.getCaptchaCode());
//        // 验证用户名和密码
//        User user = userMapper.findByUsername(request.getUsername());
//        AuthDtos.AuthResponse response = new AuthDtos.AuthResponse();
//
//        if (user != null && user.getPassword().equals(request.getPassword())) { // Password should be hashed in
//            // 生成JWT令牌 // production
//            String token = jwtUtil.genToken(user.getUsername(), user.getId());
//            response.setToken(token);
//            response.setMessage("登录成功");
//        } else {
//            throw new RuntimeException("验证失败，用户名或密码错误");
//        }
//        return response;
        validateCaptcha(request.getCaptchaKey(), request.getCaptchaCode());
        User user = userMapper.findByUsername(request.getUsername());
        if (user != null && SecurityUtil.matches(request.getPassword(), user.getPassword())) {
            String token = jwtUtil.genToken(user.getUsername(), user.getId());
            AuthDtos.AuthResponse response = new AuthDtos.AuthResponse();
            response.setToken(token);
            response.setMessage("登录成功");
            return response;
        }
        throw new RuntimeException("用户名或密码错误");
    }

    @PostMapping("/register")
    public AuthDtos.AuthResponse register(@RequestBody AuthDtos.RegisterRequest request) {
//        validateCaptcha(request.getCaptchaKey(), request.getCaptchaCode());
//
//        if (userMapper.findByUsername(request.getUsername()) != null) {
//            throw new RuntimeException("用户已经存在");
//        }
//
//        User user = new User();
//        user.setUsername(request.getUsername());
//        user.setPassword(request.getPassword()); // Hash this in production!
//        userMapper.insert(user);
//
//        String token = jwtUtil.genToken(user.getUsername(), user.getId());
//        AuthDtos.AuthResponse response = new AuthDtos.AuthResponse();
//        response.setToken(token);
//        response.setMessage("注册成功");
//        return response;
        validateCaptcha(request.getCaptchaKey(), request.getCaptchaCode());
        if (userMapper.findByUsername(request.getUsername()) != null) {
            throw new RuntimeException("用户已经存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        // 使用 SecurityUtil 加密密码
        user.setPassword(SecurityUtil.hashPassword(request.getPassword()));
        userMapper.insert(user);
        String token = jwtUtil.genToken(user.getUsername(), user.getId());
        AuthDtos.AuthResponse response = new AuthDtos.AuthResponse();
        response.setToken(token);
        response.setMessage("注册成功");
        return response;
    }

    @PostMapping("/forgot-password")
    public Map<String, String> forgotPassword(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("未找到该用户");
        }

        // 生成重置密码的令牌
        String resetToken = IdUtil.simpleUUID().substring(0, 6).toUpperCase();
        // 放入内存中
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
            throw new RuntimeException("Token无效或者过期，请刷新重试");
        }

        User user = userMapper.findByUsername(username);
        user.setPassword(newPassword);
        userMapper.update(user);

        CAPTCHA_STORE.remove("RESET_" + username);
    }

    private void validateCaptcha(String key, String code) {
        if (key == null || code == null) {
            throw new RuntimeException("请输入验证码");
        }
        String storedCode = CAPTCHA_STORE.get(key);
        if (storedCode == null) {
            throw new RuntimeException("验证码已过期");
        }
        if (!storedCode.equalsIgnoreCase(code.trim())) {
            throw new RuntimeException("验证码错误");
        }
        CAPTCHA_STORE.remove(key); // One-time use
    }
}
