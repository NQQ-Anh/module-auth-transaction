package com.example.demo.modules.transaction.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TicketCreateRequest(
    @NotBlank
    String maCn,
    @NotNull
    Long bookingId,
    @NotNull
    Long flightId,
    @NotBlank
    String passengerName,
    @NotBlank
    String residentId
) {
}
