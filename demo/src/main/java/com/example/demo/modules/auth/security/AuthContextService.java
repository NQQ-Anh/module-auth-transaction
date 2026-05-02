package com.example.demo.modules.auth.security;

import com.example.demo.common.exception.UnauthorizedException;
import org.springframework.stereotype.Service;

@Service
public class AuthContextService {

    private final JwtTokenService jwtTokenService;

    public AuthContextService(JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    public AuthPrincipal requirePrincipal(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            throw new UnauthorizedException("Missing Authorization header.");
        }
        if (!authorizationHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Authorization header must use Bearer token.");
        }
        String token = authorizationHeader.substring("Bearer ".length()).trim();
        if (token.isBlank()) {
            throw new UnauthorizedException("Bearer token is empty.");
        }
        return jwtTokenService.parseToken(token);
    }
}
