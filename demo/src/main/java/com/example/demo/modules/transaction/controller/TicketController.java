package com.example.demo.modules.transaction.controller;

import java.util.List;

import com.example.demo.common.api.ApiResponse;
import com.example.demo.modules.auth.security.AuthContextService;
import com.example.demo.modules.auth.security.AuthPrincipal;
import com.example.demo.modules.transaction.dto.TicketCreateRequest;
import com.example.demo.modules.transaction.dto.TicketDto;
import com.example.demo.modules.transaction.dto.TicketUpdateRequest;
import com.example.demo.modules.transaction.service.TicketService;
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
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;
    private final AuthContextService authContextService;

    public TicketController(TicketService ticketService, AuthContextService authContextService) {
        this.ticketService = ticketService;
        this.authContextService = authContextService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TicketDto>>> listTickets(
        @RequestHeader("Authorization") String authorizationHeader,
        @RequestHeader(value = "MaCN", required = false) String maCn
    ) {
        AuthPrincipal principal = authContextService.requirePrincipal(authorizationHeader);
        List<TicketDto> data = ticketService.listTickets(principal, maCn);
        return ResponseEntity.ok(new ApiResponse<>("success", "Lấy danh sách vé thành công.", data));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TicketDto>> createTicket(
        @RequestHeader("Authorization") String authorizationHeader,
        @Valid @RequestBody TicketCreateRequest request
    ) {
        AuthPrincipal principal = authContextService.requirePrincipal(authorizationHeader);
        TicketDto data = ticketService.createTicket(principal, request);
        return ResponseEntity.ok(new ApiResponse<>("success", "Thêm vé thành công.", data));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TicketDto>> updateTicket(
        @RequestHeader("Authorization") String authorizationHeader,
        @PathVariable("id") Long ticketId,
        @RequestHeader("MaCN") String maCn,
        @RequestBody TicketUpdateRequest request
    ) {
        AuthPrincipal principal = authContextService.requirePrincipal(authorizationHeader);
        TicketDto data = ticketService.updateTicket(principal, ticketId, maCn, request);
        return ResponseEntity.ok(new ApiResponse<>("success", "Cập nhật vé thành công.", data));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> deleteTicket(
        @RequestHeader("Authorization") String authorizationHeader,
        @PathVariable("id") Long ticketId,
        @RequestHeader("MaCN") String maCn
    ) {
        AuthPrincipal principal = authContextService.requirePrincipal(authorizationHeader);
        ticketService.deleteTicket(principal, ticketId, maCn);
        return ResponseEntity.ok(new ApiResponse<>("success", "Xóa vé thành công.", null));
    }
}
