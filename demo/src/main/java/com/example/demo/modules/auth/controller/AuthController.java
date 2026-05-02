package com.example.demo.modules.auth.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import com.example.demo.common.api.ApiResponse;
import com.example.demo.modules.auth.dto.LoginRequest;
import com.example.demo.modules.auth.dto.RegisterRequest;
import com.example.demo.modules.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(@Valid @RequestBody LoginRequest request) {
        AuthService.LoginResult result = authService.login(request.email(), request.password());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", result.token());
        data.put("role", result.role());
        data.put("user_id", result.userId());
        return ResponseEntity.ok(new ApiResponse<>("success", "Đăng nhập thành công.", data));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Map<String, Object>>> register(@Valid @RequestBody RegisterRequest request) {
        AuthService.RegisterResult result = authService.register(request);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user_id", result.userId());
        data.put("email", result.email());
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new ApiResponse<>("success", "Đăng ký tài khoản thành công.", data));
    }
}
