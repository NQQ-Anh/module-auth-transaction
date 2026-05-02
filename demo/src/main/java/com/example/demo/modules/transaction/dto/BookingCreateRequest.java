package com.example.demo.modules.transaction.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BookingCreateRequest(
    @NotBlank
    String maCn,
    @NotNull
    Long flightId,
    @NotBlank
    String passengerName,
    @NotBlank
    String residentId,
    @NotNull
    BigDecimal amount,
    String paymentMethod
) {
}
