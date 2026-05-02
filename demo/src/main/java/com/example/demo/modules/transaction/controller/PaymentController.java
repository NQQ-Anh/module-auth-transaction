package com.example.demo.modules.transaction.controller;

import com.example.demo.common.api.ApiResponse;
import com.example.demo.modules.auth.security.AuthContextService;
import com.example.demo.modules.auth.security.AuthPrincipal;
import com.example.demo.modules.transaction.dto.PaymentCreateRequest;
import com.example.demo.modules.transaction.dto.PaymentDto;
import com.example.demo.modules.transaction.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final AuthContextService authContextService;

    public PaymentController(PaymentService paymentService, AuthContextService authContextService) {
        this.paymentService = paymentService;
        this.authContextService = authContextService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentDto>> createPayment(
        @RequestHeader("Authorization") String authorizationHeader,
        @Valid @RequestBody PaymentCreateRequest request
    ) {
        AuthPrincipal principal = authContextService.requirePrincipal(authorizationHeader);
        PaymentDto data = paymentService.createPayment(principal, request);
        return ResponseEntity.ok(new ApiResponse<>("success", "Tạo thanh toán thành công.", data));
    }
}
