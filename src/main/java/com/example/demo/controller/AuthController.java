package com.example.demo.controller;

import com.example.demo.service.LoginService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@Controller
public class AuthController {

    @Autowired
    private LoginService loginService;

    @GetMapping("/api/auth/status")
    public ResponseEntity<Map<String, Boolean>> checkLoginStatus(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        String token = null;

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("token".equals(cookie.getName())) {
                    token = cookie.getValue();
                    break;
                }
            }
        }

        boolean isLoggedIn = false;
        if (token != null && !token.isEmpty()) {
            isLoggedIn = loginService.getUserByToken(token) != null;
        }

        return ResponseEntity.ok(Map.of("isLoggedIn", isLoggedIn));
    }
}