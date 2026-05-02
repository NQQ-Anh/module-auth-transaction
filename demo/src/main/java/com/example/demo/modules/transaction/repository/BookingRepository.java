package com.example.demo.modules.transaction.repository;

import java.util.List;
import java.util.Optional;

import com.example.demo.modules.transaction.entity.Booking;
import com.example.demo.modules.transaction.repository.projection.GlobalBookingProjection;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    @EntityGraph(attributePaths = {"tickets", "payment"})
    @Query("SELECT b FROM Booking b WHERE b.id = :id")
    Optional<Booking> findDetailById(@Param("id") Long id);

    @Query(value = """
        SELECT
            booking_id AS bookingId,
            user_id AS userId,
            MaCN AS maCn,
            booking_date AS bookingDate,
            status AS status
        FROM V_Global_Booking
        WHERE user_id = :userId
        """, nativeQuery = true)
    List<GlobalBookingProjection> findAllGlobalByUserId(@Param("userId") Long userId);

    @Query(value = """
        SELECT
            booking_id AS bookingId,
            user_id AS userId,
            MaCN AS maCn,
            booking_date AS bookingDate,
            status AS status
        FROM V_Global_Booking
        """, nativeQuery = true)
    List<GlobalBookingProjection> findAllGlobal();
}
