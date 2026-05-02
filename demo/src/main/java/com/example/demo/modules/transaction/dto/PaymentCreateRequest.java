package com.example.demo.modules.transaction.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PaymentCreateRequest(
    @NotBlank
    String maCn,
    @NotNull
    Long bookingId,
    @NotNull
    BigDecimal amount,
    String paymentMethod,
    String paymentStatus
) {
}
