package com.example.demo.modules.auth.service;

import com.example.demo.common.exception.BadRequestException;
import com.example.demo.common.exception.UnauthorizedException;
import com.example.demo.config.datasource.DbContextHolder;
import com.example.demo.modules.auth.dto.RegisterRequest;
import com.example.demo.modules.auth.entity.User;
import com.example.demo.modules.auth.repository.UserRepository;
import com.example.demo.modules.auth.repository.projection.GlobalUserProjection;
import com.example.demo.modules.auth.security.JwtTokenService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtTokenService jwtTokenService;

    public AuthService(UserRepository userRepository, JwtTokenService jwtTokenService) {
        this.userRepository = userRepository;
        this.jwtTokenService = jwtTokenService;
    }

    @Transactional(readOnly = true)
    public LoginResult login(String email, String password) {
        try {
            DbContextHolder.setDb(DbContextHolder.MASTER);
            GlobalUserProjection projection = userRepository.loginOnGlobalView(email, password)
                .orElseThrow(() -> new UnauthorizedException("Email hoặc mật khẩu không chính xác."));

            User user = new User();
            user.setId(projection.getUserId());
            user.setRole(projection.getRole());
            String token = jwtTokenService.generateToken(user, projection.getMaCn());

            return new LoginResult(token, projection.getRole(), projection.getUserId());
        } finally {
            DbContextHolder.clear();
        }
    }

    @Transactional
    public RegisterResult register(RegisterRequest request) {
        try {
            DbContextHolder.setDb(DbContextHolder.MASTER);

            userRepository.findByEmail(request.email()).ifPresent(existing -> {
                throw new BadRequestException("Email này đã được đăng ký trong hệ thống. Vui lòng sử dụng email khác hoặc đăng nhập.");
            });

            User user = new User();
            user.setName(request.name());
            user.setEmail(request.email());
            user.setPhone(request.phone());
            user.setPassword(request.password());
            user.setRole("customer");

            User saved = userRepository.save(user);
            return new RegisterResult(saved.getId(), saved.getEmail());
        } finally {
            DbContextHolder.clear();
        }
    }

    public record LoginResult(String token, String role, Long userId) {
    }

    public record RegisterResult(Long userId, String email) {
    }
}
