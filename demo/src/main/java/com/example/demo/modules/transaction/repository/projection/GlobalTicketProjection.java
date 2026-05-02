package com.example.demo.modules.transaction.repository.projection;

public interface GlobalTicketProjection {

    Long getTicketId();

    Long getBookingId();

    Long getFlightId();

    String getPassengerName();

    String getResidentId();
}
