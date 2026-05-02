package com.example.demo.modules.transaction.service;

import java.util.List;

import com.example.demo.common.exception.BadRequestException;
import com.example.demo.common.exception.ForbiddenException;
import com.example.demo.common.exception.NotFoundException;
import com.example.demo.config.datasource.DbContextHolder;
import com.example.demo.modules.auth.security.AuthPrincipal;
import com.example.demo.modules.transaction.dto.TicketCreateRequest;
import com.example.demo.modules.transaction.dto.TicketDto;
import com.example.demo.modules.transaction.dto.TicketUpdateRequest;
import com.example.demo.modules.transaction.entity.Booking;
import com.example.demo.modules.transaction.entity.Ticket;
import com.example.demo.modules.transaction.repository.BookingRepository;
import com.example.demo.modules.transaction.repository.TicketRepository;
import com.example.demo.modules.transaction.repository.projection.GlobalTicketProjection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final BookingRepository bookingRepository;

    public TicketService(TicketRepository ticketRepository, BookingRepository bookingRepository) {
        this.ticketRepository = ticketRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public List<TicketDto> listTickets(AuthPrincipal principal, String maCn) {
        try {
            if (isAdmin(principal.role())) {
                DbContextHolder.setDb(DbContextHolder.MASTER);
                return ticketRepository.findAllGlobal().stream().map(this::toDto).toList();
            }

            if (isStaff(principal.role())) {
                DbContextHolder.setDb(normalizeBranchCode(maCn));
                return ticketRepository.findAll().stream().map(this::toDto).toList();
            }

            throw new ForbiddenException("You are not allowed to view tickets.");
        } finally {
            DbContextHolder.clear();
        }
    }

    @Transactional
    public TicketDto createTicket(AuthPrincipal principal, TicketCreateRequest request) {
        validateStaff(principal.role());
        try {
            DbContextHolder.setDb(normalizeBranchCode(request.maCn()));
            Booking booking = bookingRepository.findById(request.bookingId())
                .orElseThrow(() -> new NotFoundException("Booking not found."));

            Ticket ticket = new Ticket();
            ticket.setBooking(booking);
            ticket.setFlightId(request.flightId());
            ticket.setPassengerName(request.passengerName());
            ticket.setResidentId(request.residentId());

            return toDto(ticketRepository.save(ticket));
        } finally {
            DbContextHolder.clear();
        }
    }

    @Transactional
    public TicketDto updateTicket(AuthPrincipal principal, Long ticketId, String maCn, TicketUpdateRequest request) {
        validateStaff(principal.role());
        try {
            DbContextHolder.setDb(normalizeBranchCode(maCn));
            Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket not found."));

            if (request.flightId() != null) {
                ticket.setFlightId(request.flightId());
            }
            if (request.passengerName() != null) {
                ticket.setPassengerName(request.passengerName());
            }
            if (request.residentId() != null) {
                ticket.setResidentId(request.residentId());
            }

            return toDto(ticketRepository.save(ticket));
        } finally {
            DbContextHolder.clear();
        }
    }

    @Transactional
    public void deleteTicket(AuthPrincipal principal, Long ticketId, String maCn) {
        validateStaff(principal.role());
        try {
            DbContextHolder.setDb(normalizeBranchCode(maCn));
            if (!ticketRepository.existsById(ticketId)) {
                throw new NotFoundException("Ticket not found.");
            }
            ticketRepository.deleteById(ticketId);
        } finally {
            DbContextHolder.clear();
        }
    }

    private TicketDto toDto(Ticket ticket) {
        return new TicketDto(
            ticket.getId(),
            ticket.getBooking().getId(),
            ticket.getFlightId(),
            ticket.getPassengerName(),
            ticket.getResidentId()
        );
    }

    private TicketDto toDto(GlobalTicketProjection projection) {
        return new TicketDto(
            projection.getTicketId(),
            projection.getBookingId(),
            projection.getFlightId(),
            projection.getPassengerName(),
            projection.getResidentId()
        );
    }

    private boolean isAdmin(String role) {
        return role != null && "admin".equalsIgnoreCase(role.trim());
    }

    private boolean isStaff(String role) {
        return role != null && "br_staff".equalsIgnoreCase(role.trim());
    }

    private void validateStaff(String role) {
        if (!isStaff(role)) {
            throw new ForbiddenException("Only br_staff can perform ticket write actions.");
        }
    }

    private String normalizeBranchCode(String maCn) {
        if (maCn == null || maCn.isBlank()) {
            throw new BadRequestException("MaCN is required.");
        }
        return maCn.trim().toUpperCase();
    }
}
