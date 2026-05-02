package com.example.demo.modules.transaction.service;

import java.time.LocalDateTime;

import com.example.demo.common.exception.BadRequestException;
import com.example.demo.common.exception.ForbiddenException;
import com.example.demo.common.exception.NotFoundException;
import com.example.demo.config.datasource.DbContextHolder;
import com.example.demo.modules.auth.security.AuthPrincipal;
import com.example.demo.modules.transaction.dto.PaymentCreateRequest;
import com.example.demo.modules.transaction.dto.PaymentDto;
import com.example.demo.modules.transaction.entity.Booking;
import com.example.demo.modules.transaction.entity.Payment;
import com.example.demo.modules.transaction.repository.BookingRepository;
import com.example.demo.modules.transaction.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    public PaymentService(PaymentRepository paymentRepository, BookingRepository bookingRepository) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public PaymentDto createPayment(AuthPrincipal principal, PaymentCreateRequest request) {
        validateCustomerOrStaff(principal.role());
        try {
            String branchCode = normalizeBranchCode(request.maCn());
            DbContextHolder.setDb(branchCode);

            Booking booking = bookingRepository.findById(request.bookingId())
                .orElseThrow(() -> new NotFoundException("Booking not found."));

            if (isCustomer(principal.role()) && !booking.getUserId().equals(principal.userId())) {
                throw new ForbiddenException("Customer can only pay own booking.");
            }

            paymentRepository.findByBooking_Id(booking.getId()).ifPresent(existing -> {
                throw new BadRequestException("Payment already exists for this booking.");
            });

            Payment payment = new Payment();
            payment.setBooking(booking);
            payment.setAmount(request.amount());
            payment.setPaymentMethod(defaultString(request.paymentMethod(), "cash"));
            payment.setPaymentStatus(defaultString(request.paymentStatus(), "success"));
            payment.setPaymentTime(LocalDateTime.now());
            Payment saved = paymentRepository.save(payment);

            if ("success".equalsIgnoreCase(saved.getPaymentStatus())) {
                booking.setStatus("confirmed");
            } else {
                booking.setStatus("pending");
            }
            bookingRepository.save(booking);

            return toDto(saved);
        } finally {
            DbContextHolder.clear();
        }
    }

    private PaymentDto toDto(Payment payment) {
        return new PaymentDto(
            payment.getId(),
            payment.getBooking().getId(),
            payment.getAmount(),
            payment.getPaymentMethod(),
            payment.getPaymentStatus(),
            payment.getPaymentTime()
        );
    }

    private boolean isStaff(String role) {
        return role != null && "br_staff".equalsIgnoreCase(role.trim());
    }

    private boolean isCustomer(String role) {
        return role != null && "customer".equalsIgnoreCase(role.trim());
    }

    private void validateCustomerOrStaff(String role) {
        if (!isCustomer(role) && !isStaff(role)) {
            throw new ForbiddenException("Only customer or br_staff can create payment.");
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
