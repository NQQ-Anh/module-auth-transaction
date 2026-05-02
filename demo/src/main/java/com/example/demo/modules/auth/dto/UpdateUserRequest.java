package com.example.demo.modules.auth.dto;

public record UpdateUserRequest(
    String name,
    String email,
    String password,
    String phone,
    String role
) {
}
