package com.devlabs.servicedesk.controller;

import com.devlabs.servicedesk.dto.CreateTicketRequest;
import com.devlabs.servicedesk.dto.TicketResponse;
import com.devlabs.servicedesk.dto.TicketPageResponse;
import com.devlabs.servicedesk.dto.UpdateTicketStatusRequest;
import com.devlabs.servicedesk.entity.Ticket;
import com.devlabs.servicedesk.service.TicketService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // Create ticket
    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(
            @Valid @RequestBody CreateTicketRequest request) {

        TicketResponse savedTicket = ticketService.createTicket(
                request.getTitle(),
                request.getDescription(),
                request.getPriority()
        );

        return ResponseEntity.status(201).body(savedTicket);
    }

    // Get all tickets with optional filters and pagination
    @GetMapping
    public ResponseEntity<TicketPageResponse> getTickets(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        TicketPageResponse response = ticketService.getTickets(
                status,
                priority,
                page,
                size
        );

        return ResponseEntity.ok(response);
    }

    // Get ticket by ID
    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> getTicketById(
            @PathVariable Long id) {

        TicketResponse ticket = ticketService.getTicketById(id);

        return ResponseEntity.ok(ticket);
    }

}
