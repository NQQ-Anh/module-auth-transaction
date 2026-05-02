package com.example.demo.modules.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentDto(
    Long paymentId,
    Long bookingId,
    BigDecimal amount,
    String paymentMethod,
    String paymentStatus,
    LocalDateTime paymentTime
) {
}
