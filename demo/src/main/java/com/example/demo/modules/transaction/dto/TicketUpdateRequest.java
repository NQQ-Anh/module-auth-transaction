package com.example.demo.modules.transaction.dto;

public record TicketUpdateRequest(
    Long flightId,
    String passengerName,
    String residentId
) {
}
