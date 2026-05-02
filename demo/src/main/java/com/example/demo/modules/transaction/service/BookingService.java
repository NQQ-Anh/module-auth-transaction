package com.example.demo.modules.transaction.service;

import java.time.LocalDateTime;
import java.util.List;

import com.example.demo.common.exception.BadRequestException;
import com.example.demo.common.exception.ForbiddenException;
import com.example.demo.common.exception.NotFoundException;
import com.example.demo.config.datasource.DbContextHolder;
import com.example.demo.modules.auth.security.AuthPrincipal;
import com.example.demo.modules.transaction.dto.BookingCreateRequest;
import com.example.demo.modules.transaction.dto.BookingDetailDto;
import com.example.demo.modules.transaction.dto.BookingDto;
import com.example.demo.modules.transaction.dto.PaymentDto;
import com.example.demo.modules.transaction.dto.TicketDto;
import com.example.demo.modules.transaction.entity.Booking;
import com.example.demo.modules.transaction.entity.Payment;
import com.example.demo.modules.transaction.entity.Ticket;
import com.example.demo.modules.transaction.repository.BookingRepository;
import com.example.demo.modules.transaction.repository.PaymentRepository;
import com.example.demo.modules.transaction.repository.TicketRepository;
import com.example.demo.modules.transaction.repository.projection.GlobalBookingProjection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;
    private final PaymentRepository paymentRepository;

    public BookingService(
        BookingRepository bookingRepository,
        TicketRepository ticketRepository,
        PaymentRepository paymentRepository
    ) {
        this.bookingRepository = bookingRepository;
        this.ticketRepository = ticketRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public BookingDto createBooking(AuthPrincipal principal, BookingCreateRequest request) {
        validateCustomer(principal.role());
        try {
            String branchCode = normalizeBranchCode(request.maCn());
            DbContextHolder.setDb(branchCode);

            Booking booking = new Booking();
            booking.setUserId(principal.userId());
            booking.setMaCn(branchCode);
            booking.setBookingDate(LocalDateTime.now());
            booking.setStatus("confirmed");
            Booking savedBooking = bookingRepository.save(booking);

            Ticket ticket = new Ticket();
            ticket.setBooking(savedBooking);
            ticket.setFlightId(request.flightId());
            ticket.setPassengerName(request.passengerName());
            ticket.setResidentId(request.residentId());
            ticketRepository.save(ticket);

            Payment payment = new Payment();
            payment.setBooking(savedBooking);
            payment.setAmount(request.amount());
            payment.setPaymentMethod(defaultString(request.paymentMethod(), "cash"));
            payment.setPaymentStatus("success");
            payment.setPaymentTime(LocalDateTime.now());
            paymentRepository.save(payment);

            return toBookingDto(savedBooking);
        } finally {
            DbContextHolder.clear();
        }
    }

    @Transactional(readOnly = true)
    public List<BookingDto> getMyBookings(AuthPrincipal principal) {
        validateCustomer(principal.role());
        try {
            DbContextHolder.setDb(DbContextHolder.MASTER);
            return bookingRepository.findAllGlobalByUserId(principal.userId())
                .stream()
                .map(this::toBookingDto)
                .toList();
        } finally {
            DbContextHolder.clear();
        }
    }

    @Transactional(readOnly = true)
    public List<BookingDto> listBookings(AuthPrincipal principal, String maCn) {
        try {
            if (isAdmin(principal.role())) {
                DbContextHolder.setDb(DbContextHolder.MASTER);
                return bookingRepository.findAllGlobal().stream().map(this::toBookingDto).toList();
            }

            if (isStaff(principal.role())) {
                DbContextHolder.setDb(normalizeBranchCode(maCn));
                return bookingRepository.findAll().stream().map(this::toBookingDto).toList();
            }

            throw new ForbiddenException("You are not allowed to view bookings.");
        } finally {
            DbContextHolder.clear();
        }
    }

    @Transactional(readOnly = true)
    public BookingDetailDto getBookingDetail(AuthPrincipal principal, Long bookingId, String maCn) {
        try {
            DbContextHolder.setDb(normalizeBranchCode(maCn));
            Booking booking = bookingRepository.findDetailById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found."));

            if (isCustomer(principal.role()) && !booking.getUserId().equals(principal.userId())) {
                throw new ForbiddenException("You are not allowed to view this booking.");
            }

            List<TicketDto> tickets = booking.getTickets().stream()
                .map(ticket -> new TicketDto(
                    ticket.getId(),
                    ticket.getBooking().getId(),
                    ticket.getFlightId(),
                    ticket.getPassengerName(),
                    ticket.getResidentId()
                ))
                .toList();

            PaymentDto paymentDto = booking.getPayment() == null ? null : new PaymentDto(
                booking.getPayment().getId(),
                booking.getId(),
                booking.getPayment().getAmount(),
                booking.getPayment().getPaymentMethod(),
                booking.getPayment().getPaymentStatus(),
                booking.getPayment().getPaymentTime()
            );

            return new BookingDetailDto(
                booking.getId(),
                booking.getUserId(),
                booking.getMaCn(),
                booking.getBookingDate(),
                booking.getStatus(),
                paymentDto,
                tickets,
                tickets.size()
            );
        } finally {
            DbContextHolder.clear();
        }
    }

    @Transactional
    public BookingDto cancelBooking(AuthPrincipal principal, Long bookingId, String maCn) {
        validateCustomer(principal.role());
        try {
            DbContextHolder.setDb(normalizeBranchCode(maCn));
            Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found."));

            if (!booking.getUserId().equals(principal.userId())) {
                throw new ForbiddenException("You can only cancel your own booking.");
            }

            booking.setStatus("cancelled");
            Booking saved = bookingRepository.save(booking);
            return toBookingDto(saved);
        } finally {
            DbContextHolder.clear();
        }
    }

    @Transactional
    public void deleteBooking(AuthPrincipal principal, Long bookingId, String maCn) {
        validateStaffOrAdmin(principal.role());
        try {
            DbContextHolder.setDb(normalizeBranchCode(maCn));
            if (!bookingRepository.existsById(bookingId)) {
                throw new NotFoundException("Booking not found.");
            }
            bookingRepository.deleteById(bookingId);
        } finally {
            DbContextHolder.clear();
        }
    }

    private BookingDto toBookingDto(Booking booking) {
        return new BookingDto(
            booking.getId(),
            booking.getUserId(),
            booking.getMaCn(),
            booking.getBookingDate(),
            booking.getStatus()
        );
    }

    private BookingDto toBookingDto(GlobalBookingProjection projection) {
        return new BookingDto(
            projection.getBookingId(),
            projection.getUserId(),
            projection.getMaCn(),
            projection.getBookingDate(),
            projection.getStatus()
        );
    }

    private boolean isAdmin(String role) {
        return role != null && "admin".equalsIgnoreCase(role.trim());
    }

    private boolean isStaff(String role) {
        return role != null && "br_staff".equalsIgnoreCase(role.trim());
    }

    private boolean isCustomer(String role) {
        return role != null && "customer".equalsIgnoreCase(role.trim());
    }

    private void validateCustomer(String role) {
        if (!isCustomer(role)) {
            throw new ForbiddenException("Only customer can perform this action.");
        }
    }

    private void validateStaffOrAdmin(String role) {
        if (!isStaff(role) && !isAdmin(role)) {
            throw new ForbiddenException("Only br_staff or admin can perform this action.");
        }
    }

    private String normalizeBranchCode(String maCn) {
        if (maCn == null || maCn.isBlank()) {
            throw new BadRequestException("MaCN is required.");
        }
        return maCn.trim().toUpperCase();
    }

    private String defaultString(String value, String defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value;
    }
}
