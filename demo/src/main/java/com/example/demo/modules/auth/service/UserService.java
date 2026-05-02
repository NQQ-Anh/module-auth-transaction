package com.example.demo.modules.auth.service;

import java.util.List;

import com.example.demo.common.exception.BadRequestException;
import com.example.demo.common.exception.ForbiddenException;
import com.example.demo.common.exception.NotFoundException;
import com.example.demo.config.datasource.DbContextHolder;
import com.example.demo.modules.auth.dto.CreateUserRequest;
import com.example.demo.modules.auth.dto.UpdateUserRequest;
import com.example.demo.modules.auth.dto.UpdateUserRoleRequest;
import com.example.demo.modules.auth.dto.UserDto;
import com.example.demo.modules.auth.dto.UserUpdateMeRequest;
import com.example.demo.modules.auth.entity.User;
import com.example.demo.modules.auth.repository.UserRepository;
import com.example.demo.modules.auth.repository.projection.GlobalUserProjection;
import com.example.demo.modules.auth.security.AuthPrincipal;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private static final String USER_DELETE_FAIL_MESSAGE = "Không thể xóa tài khoản này vì người dùng đang có lịch sử giao dịch trong hệ thống.";

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserDto getMe(AuthPrincipal principal) {
        try {
            DbContextHolder.setDb(DbContextHolder.MASTER);
            User user = userRepository.findById(principal.userId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy người dùng."));
            return toUserDto(user, principal.maCn());
        } finally {
            DbContextHolder.clear();
        }
    }

    @Transactional
    public UserDto updateMe(AuthPrincipal principal, UserUpdateMeRequest request) {
        try {
            DbContextHolder.setDb(DbContextHolder.MASTER);
            User user = userRepository.findById(principal.userId())
                .orElseThrow(() -> new NotFoundException("Không tìm thấy người dùng."));

            if (request.email() != null && userRepository.existsByEmailAndIdNot(request.email(), user.getId())) {
                throw new BadRequestException("Cập nhật thất bại.");
            }
            if (request.phone() != null && !request.phone().isBlank() && userRepository.existsByPhoneAndIdNot(request.phone(), user.getId())) {
                throw new BadRequestException("Cập nhật thất bại.");
            }

            if (request.name() != null) {
                user.setName(request.name());
            }
            if (request.email() != null) {
                user.setEmail(request.email());
            }
            if (request.phone() != null) {
                user.setPhone(request.phone());
            }
            if (request.password() != null) {
                user.setPassword(request.password());
            }

            return toUserDto(userRepository.save(user), principal.maCn());
        } finally {
            DbContextHolder.clear();
        }
    }

    @Transactional(readOnly = true)
    public List<UserDto> listUsers(AuthPrincipal principal) {
        try {
            DbContextHolder.setDb(DbContextHolder.MASTER);

            if (isStaff(principal.role())) {
                if (principal.maCn() == null || principal.maCn().isBlank()) {
                    throw new BadRequestException("Không xác định được chi nhánh của nhân viên.");
                }
                return userRepository.findAllByBranchOnGlobalView(principal.maCn().trim().toUpperCase())
                    .stream()
                    .map(this::toUserDto)
                    .toList();
            }

            if (isAdmin(principal.role())) {
                return userRepository.findAllOnGlobalView().stream().map(this::toUserDto).toList();
            }

            throw new ForbiddenException("Bạn không có quyền xem danh sách người dùng.");
        } finally {
            DbContextHolder.clear();
        }
    }

    @Transactional
    public UserDto createUser(AuthPrincipal principal, CreateUserRequest request) {
        validateStaff(principal.role());
        try {
            DbContextHolder.setDb(DbContextHolder.MASTER);

            if (userRepository.findByEmail(request.email()).isPresent()) {
                throw new BadRequestException("Tài khoản đã tồn tại.");
            }
            if (request.phone() != null && !request.phone().isBlank() && userRepository.findByPhone(request.phone()).isPresent()) {
                throw new BadRequestException("Tài khoản đã tồn tại.");
            }

            User user = new User();
            user.setName(request.name());
            user.setEmail(request.email());
            user.setPassword(request.password());
            user.setPhone(request.phone());
            user.setRole(normalizeRole(request.role()));

            return toUserDto(userRepository.save(user), principal.maCn());
        } finally {
            DbContextHolder.clear();
        }
    }

    @Transactional
    public UserDto updateUser(AuthPrincipal principal, Long id, UpdateUserRequest request) {
        validateStaff(principal.role());
        try {
            DbContextHolder.setDb(DbContextHolder.MASTER);
            User user = userRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Không thể cập nhật"));

            if (request.email() != null && userRepository.existsByEmailAndIdNot(request.email(), id)) {
                throw new BadRequestException("Không thể cập nhật");
            }
            if (request.phone() != null && !request.phone().isBlank() && userRepository.existsByPhoneAndIdNot(request.phone(), id)) {
                throw new BadRequestException("Không thể cập nhật");
            }

            if (request.name() != null) {
                user.setName(request.name());
            }
            if (request.email() != null) {
                user.setEmail(request.email());
            }
            if (request.phone() != null) {
                user.setPhone(request.phone());
            }
            if (request.password() != null) {
                user.setPassword(request.password());
            }
            if (request.role() != null) {
                user.setRole(normalizeRole(request.role()));
            }

            return toUserDto(userRepository.save(user), principal.maCn());
        } finally {
            DbContextHolder.clear();
        }
    }

    @Transactional
    public void deleteUser(AuthPrincipal principal, Long id) {
        validateStaff(principal.role());
        try {
            DbContextHolder.setDb(DbContextHolder.MASTER);
            if (!userRepository.existsById(id)) {
                throw new BadRequestException(USER_DELETE_FAIL_MESSAGE);
            }
            userRepository.deleteById(id);
        } catch (DataIntegrityViolationException ex) {
            throw new BadRequestException(USER_DELETE_FAIL_MESSAGE);
        } finally {
            DbContextHolder.clear();
        }
    }

    @Transactional
    public UserDto updateUserRole(AuthPrincipal principal, Long id, UpdateUserRoleRequest request) {
        if (!isAdmin(principal.role())) {
            throw new ForbiddenException("Chỉ admin được phân quyền.");
        }

        try {
            DbContextHolder.setDb(DbContextHolder.MASTER);
            User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy người dùng."));
            user.setRole(normalizeRole(request.role()));
            return toUserDto(userRepository.save(user), principal.maCn());
        } finally {
            DbContextHolder.clear();
        }
    }

    private void validateStaff(String role) {
        if (!isStaff(role)) {
            throw new ForbiddenException("Chỉ nhân viên trạm được phép thực hiện thao tác này.");
        }
    }

    private boolean isAdmin(String role) {
        return role != null && "admin".equalsIgnoreCase(role.trim());
    }

    private boolean isStaff(String role) {
        return role != null && "br_staff".equalsIgnoreCase(role.trim());
    }

    private String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            throw new BadRequestException("Role không hợp lệ.");
        }
        String normalized = role.trim().toLowerCase();
        if (!"admin".equals(normalized) && !"br_staff".equals(normalized) && !"customer".equals(normalized)) {
            throw new BadRequestException("Role không hợp lệ.");
        }
        return normalized;
    }

    private UserDto toUserDto(User user, String maCn) {
        return new UserDto(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getPhone(),
            user.getRole(),
            maCn
        );
    }

    private UserDto toUserDto(GlobalUserProjection projection) {
        return new UserDto(
            projection.getUserId(),
            projection.getName(),
            projection.getEmail(),
            projection.getPhone(),
            projection.getRole(),
            projection.getMaCn()
        );
    }
}
