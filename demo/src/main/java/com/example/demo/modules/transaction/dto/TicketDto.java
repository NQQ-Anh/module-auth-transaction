package com.example.demo.modules.transaction.dto;

public record TicketDto(
    Long ticketId,
    Long bookingId,
    Long flightId,
    String passengerName,
    String residentId
) {
}
