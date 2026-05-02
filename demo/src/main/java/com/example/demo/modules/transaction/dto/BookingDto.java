package com.example.demo.modules.transaction.dto;

import java.time.LocalDateTime;

public record BookingDto(
    Long bookingId,
    Long userId,
    String maCn,
    LocalDateTime bookingDate,
    String status
) {
}
