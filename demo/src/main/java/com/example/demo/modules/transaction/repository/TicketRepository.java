package com.example.demo.modules.transaction.repository;

import java.util.List;

import com.example.demo.modules.transaction.entity.Ticket;
import com.example.demo.modules.transaction.repository.projection.GlobalTicketProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findByBooking_Id(Long bookingId);

    @Query(value = """
        SELECT
            ticket_id AS ticketId,
            booking_id AS bookingId,
            flight_id AS flightId,
            passenger_name AS passengerName,
            resident_id AS residentId
        FROM V_Global_Ticket
        """, nativeQuery = true)
    List<GlobalTicketProjection> findAllGlobal();
}
