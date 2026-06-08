package com.session21_mini_project.controller;

import com.session21_mini_project.dto.*;
import com.session21_mini_project.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenRefreshResponse> refresh(@RequestBody TokenRefreshRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request.getRefreshToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest request, @RequestBody(required = false) TokenRefreshRequest refreshRequest) {
        String authHeader = request.getHeader("Authorization");
        String accessToken = null;
        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            accessToken = authHeader.substring(7);
        }
        
        String refreshToken = null;
        if (refreshRequest != null) {
            refreshToken = refreshRequest.getRefreshToken();
        }

        authService.logout(accessToken, refreshToken);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Đăng xuất thành công, các token đã bị vô hiệu hóa");
        return ResponseEntity.ok(response);
    }
}
