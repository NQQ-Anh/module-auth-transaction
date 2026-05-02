package com.example.demo.modules.auth.security;

public record AuthPrincipal(
    Long userId,
    String role,
    String maCn
) {
}
