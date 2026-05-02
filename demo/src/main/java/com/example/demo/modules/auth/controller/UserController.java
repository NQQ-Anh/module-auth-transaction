package com.example.demo.modules.auth.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.example.demo.common.api.ApiResponse;
import com.example.demo.modules.auth.dto.CreateUserRequest;
import com.example.demo.modules.auth.dto.UpdateUserRequest;
import com.example.demo.modules.auth.dto.UpdateUserRoleRequest;
import com.example.demo.modules.auth.dto.UserDto;
import com.example.demo.modules.auth.dto.UserUpdateMeRequest;
import com.example.demo.modules.auth.security.AuthContextService;
import com.example.demo.modules.auth.security.AuthPrincipal;
import com.example.demo.modules.auth.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final AuthContextService authContextService;

    public UserController(UserService userService, AuthContextService authContextService) {
        this.userService = userService;
        this.authContextService = authContextService;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMe(@RequestHeader("Authorization") String authorizationHeader) {
        AuthPrincipal principal = authContextService.requirePrincipal(authorizationHeader);
        UserDto user = userService.getMe(principal);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user_id", user.userId());
        data.put("name", user.name());
        data.put("phone", user.phone());
        return ResponseEntity.ok(new ApiResponse<>("success", "Lấy thông tin hồ sơ thành công.", data));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateMe(
        @RequestHeader("Authorization") String authorizationHeader,
        @RequestBody UserUpdateMeRequest request
    ) {
        AuthPrincipal principal = authContextService.requirePrincipal(authorizationHeader);
        UserDto user = userService.updateMe(principal, request);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user_id", user.userId());
        data.put("name", user.name());
        data.put("email", user.email());
        data.put("phone", user.phone());
        return ResponseEntity.ok(new ApiResponse<>("success", "Thông tin tài khoản và hồ sơ đã được cập nhật thành công.", data));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> listUsers(
        @RequestHeader("Authorization") String authorizationHeader
    ) {
        AuthPrincipal principal = authContextService.requirePrincipal(authorizationHeader);
        List<Map<String, Object>> data = userService.listUsers(principal).stream().map(user -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("user_id", user.userId());
            item.put("email", user.email());
            item.put("role", user.role());
            return item;
        }).toList();
        return ResponseEntity.ok(new ApiResponse<>("success", "Lấy danh sách khách hàng tại chi nhánh thành công.", data));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> createUser(
        @RequestHeader("Authorization") String authorizationHeader,
        @Valid @RequestBody CreateUserRequest request
    ) {
        AuthPrincipal principal = authContextService.requirePrincipal(authorizationHeader);
        UserDto user = userService.createUser(principal, request);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user_id", user.userId());
        data.put("email", user.email());
        data.put("role", user.role());
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new ApiResponse<>("success", "Đã tạo tài khoản người dùng mới thành công.", data));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateUser(
        @RequestHeader("Authorization") String authorizationHeader,
        @PathVariable("id") Long id,
        @RequestBody UpdateUserRequest request
    ) {
        AuthPrincipal principal = authContextService.requirePrincipal(authorizationHeader);
        UserDto user = userService.updateUser(principal, id, request);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user_id", user.userId());
        data.put("name", user.name());
        data.put("email", user.email());
        data.put("phone", user.phone());
        data.put("role", user.role());
        return ResponseEntity.ok(new ApiResponse<>("success", "Toàn bộ thông tin người dùng đã được cập nhật thành công.", data));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> deleteUser(
        @RequestHeader("Authorization") String authorizationHeader,
        @PathVariable("id") Long id
    ) {
        AuthPrincipal principal = authContextService.requirePrincipal(authorizationHeader);
        userService.deleteUser(principal, id);
        return ResponseEntity.ok(new ApiResponse<>("success", "Xóa tài khoản người dùng thành công.", null));
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateRole(
        @RequestHeader("Authorization") String authorizationHeader,
        @PathVariable("id") Long id,
        @Valid @RequestBody UpdateUserRoleRequest request
    ) {
        AuthPrincipal principal = authContextService.requirePrincipal(authorizationHeader);
        UserDto user = userService.updateUserRole(principal, id, request);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user_id", user.userId());
        data.put("role", user.role());
        return ResponseEntity.ok(new ApiResponse<>("success", "Cập nhật quyền hạn cho tài khoản thành công.", data));
    }
}
