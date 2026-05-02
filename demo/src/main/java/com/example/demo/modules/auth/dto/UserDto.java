package com.example.demo.modules.auth.dto;

public record UserDto(
    Long userId,
    String name,
    String email,
    String phone,
    String role,
    String maCn
) {
}
