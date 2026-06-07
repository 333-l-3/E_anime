package com.example.demo.controller;

import com.example.demo.service.LoginService;
import com.example.demo.common.RedisKeyPrefix;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Slf4j
@Controller
public class LoginController {

    @Autowired
    private LoginService loginService;

    @GetMapping("/login")
    public String toLogin() {
        return "login.html";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String user,
                          @RequestParam String pwd,
                          HttpServletResponse response) {
        String token = loginService.login(user, pwd);
        log.info("登录结果 - 用户: {}, 成功: {} ，", user, token );

        if (token != null) {
            // 登录成功，Token 写入 Cookie
            Cookie cookie = new Cookie("token", token);
            cookie.setPath("/");           // 整个站点可用
            cookie.setMaxAge(7 * 24 * 60 * 60); // 7天
            cookie.setHttpOnly(true); // 防止 JS 读取
            response.addCookie(cookie);
            return "redirect:/index.html";
        }
        return "redirect:/login.html?error=1";
    }

    @GetMapping("/register")
    public String toRegister() {
        return "register.html";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String user,
                             @RequestParam String pwd) {
        boolean success = loginService.register(user, pwd);
        log.info("注册 - 用户: {}, 结果: {}", user, success);
        return success ? "redirect:/login?registered=true" : "redirect:/register?error=exists";
    }

    /** 登出 */
    @GetMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        // 从 Cookie 获取 token
        String token = getTokenFromCookie(request);
        if (token != null && !token.isEmpty()) {
            // 检查Redis
            String tokenKey = RedisKeyPrefix.USER_TOKEN + token;
            log.info("登出操作 - 准备删除Redis中的键: {}", tokenKey);
            loginService.logout(token);
        } else {
            log.info("登出操作 - 未找到有效的token");
        }

        // 清除 Cookie
        Cookie cookie = new Cookie("token", "");
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        return "redirect:/login.html";
    }

    /** 从 Cookie 中获取 Token */
    private String getTokenFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("token".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}