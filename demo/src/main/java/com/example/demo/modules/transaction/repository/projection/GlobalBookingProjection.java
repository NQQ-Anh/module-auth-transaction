package com.example.demo.modules.transaction.repository.projection;

import java.time.LocalDateTime;

public interface GlobalBookingProjection {

    Long getBookingId();

    Long getUserId();

    String getMaCn();

    LocalDateTime getBookingDate();

    String getStatus();
}
