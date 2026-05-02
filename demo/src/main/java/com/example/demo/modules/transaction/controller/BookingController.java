package com.example.demo.modules.transaction.controller;

import java.util.List;

import com.example.demo.common.api.ApiResponse;
import com.example.demo.modules.auth.security.AuthContextService;
import com.example.demo.modules.auth.security.AuthPrincipal;
import com.example.demo.modules.transaction.dto.BookingCreateRequest;
import com.example.demo.modules.transaction.dto.BookingDetailDto;
import com.example.demo.modules.transaction.dto.BookingDto;
import com.example.demo.modules.transaction.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final AuthContextService authContextService;

    public BookingController(BookingService bookingService, AuthContextService authContextService) {
        this.bookingService = bookingService;
        this.authContextService = authContextService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BookingDto>> createBooking(
        @RequestHeader("Authorization") String authorizationHeader,
        @Valid @RequestBody BookingCreateRequest request
    ) {
        AuthPrincipal principal = authContextService.requirePrincipal(authorizationHeader);
        BookingDto data = bookingService.createBooking(principal, request);
        return ResponseEntity.ok(new ApiResponse<>("success", "Tạo đơn đặt vé thành công.", data));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<BookingDto>>> getMyBookings(
        @RequestHeader("Authorization") String authorizationHeader
    ) {
        AuthPrincipal principal = authContextService.requirePrincipal(authorizationHeader);
        List<BookingDto> data = bookingService.getMyBookings(principal);
        return ResponseEntity.ok(new ApiResponse<>("success", "Lấy lịch sử đặt vé thành công.", data));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BookingDto>>> listBookings(
        @RequestHeader("Authorization") String authorizationHeader,
        @RequestHeader(value = "MaCN", required = false) String maCn
    ) {
        AuthPrincipal principal = authContextService.requirePrincipal(authorizationHeader);
        List<BookingDto> data = bookingService.listBookings(principal, maCn);
        return ResponseEntity.ok(new ApiResponse<>("success", "Lấy danh sách đơn đặt vé thành công.", data));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingDetailDto>> getBookingDetail(
        @RequestHeader("Authorization") String authorizationHeader,
        @PathVariable("id") Long bookingId,
        @RequestHeader("MaCN") String maCn
    ) {
        AuthPrincipal principal = authContextService.requirePrincipal(authorizationHeader);
        BookingDetailDto data = bookingService.getBookingDetail(principal, bookingId, maCn);
        return ResponseEntity.ok(new ApiResponse<>("success", "Lấy chi tiết đơn đặt vé thành công.", data));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingDto>> cancelBooking(
        @RequestHeader("Authorization") String authorizationHeader,
        @PathVariable("id") Long bookingId,
        @RequestHeader("MaCN") String maCn
    ) {
        AuthPrincipal principal = authContextService.requirePrincipal(authorizationHeader);
        BookingDto data = bookingService.cancelBooking(principal, bookingId, maCn);
        return ResponseEntity.ok(new ApiResponse<>("success", "Hủy đơn đặt vé thành công.", data));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> deleteBooking(
        @RequestHeader("Authorization") String authorizationHeader,
        @PathVariable("id") Long bookingId,
        @RequestHeader("MaCN") String maCn
    ) {
        AuthPrincipal principal = authContextService.requirePrincipal(authorizationHeader);
        bookingService.deleteBooking(principal, bookingId, maCn);
        return ResponseEntity.ok(new ApiResponse<>("success", "Xóa đơn đặt vé thành công.", null));
    }
}
