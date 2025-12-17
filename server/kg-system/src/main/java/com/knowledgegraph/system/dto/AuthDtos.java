package com.knowledgegraph.system.dto;

import lombok.Data;

public class AuthDtos {
    @Data
    public static class LoginRequest {
        private String username;
        private String password;
        private String captchaCode;
        private String captchaKey; // UUID from client to match captcha
    }

    @Data
    public static class RegisterRequest {
        private String username;
        private String password;
        private String captchaCode;
        private String captchaKey;
    }

    @Data
    public static class AuthResponse {
        private String token;
        private String message;
    }

    @Data
    public static class CaptchaResponse {
        private String uuid;
        private String imageBase64;
    }
}
