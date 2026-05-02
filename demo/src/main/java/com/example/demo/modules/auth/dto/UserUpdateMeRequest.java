package com.example.demo.modules.auth.dto;

public record UserUpdateMeRequest(
    String name,
    String email,
    String phone,
    String password
) {
}
