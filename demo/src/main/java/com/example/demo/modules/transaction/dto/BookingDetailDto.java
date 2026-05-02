package com.example.demo.modules.transaction.dto;

import java.time.LocalDateTime;
import java.util.List;

public record BookingDetailDto(
    Long bookingId,
    Long userId,
    String maCn,
    LocalDateTime bookingDate,
    String status,
    PaymentDto payment,
    List<TicketDto> tickets,
    Integer totalTickets
) {
}
