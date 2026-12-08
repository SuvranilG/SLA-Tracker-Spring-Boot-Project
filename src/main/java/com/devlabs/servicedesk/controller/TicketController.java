package com.devlabs.servicedesk.controller;

import com.devlabs.servicedesk.dto.*;
import com.devlabs.servicedesk.entity.Ticket;
import com.devlabs.servicedesk.repository.TicketRepository;
import com.devlabs.servicedesk.service.TicketService;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;
    private final TicketRepository ticketRepository;

    public TicketController(TicketService ticketService, TicketRepository ticketRepository) {
        this.ticketService = ticketService;
        this.ticketRepository = ticketRepository;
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
            @RequestParam(defaultValue = "20") int size, Pageable pageable) {

        TicketPageResponse response = ticketService.getTickets(
                status,
                priority,
                page,
                size
        );

//        ticketRepository.searchTickets(status,
//                priority, pageable);

        return ResponseEntity.ok(response);
    }

    // Get ticket by ID
    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> getTicketById(
            @PathVariable Long id) {

        TicketResponse ticket = ticketService.getTicketById(id);

        return ResponseEntity.ok(ticket);
    }

    @PatchMapping("/{id}/claim")
    public TicketResponse claimTicket(
            @PathVariable Long id) {

        return ticketService.claimTicket(id);
    }

    @PatchMapping("/{id}/assign")
    public TicketResponse assignTicket(
            @PathVariable Long id,
            @Valid @RequestBody AssignTicketRequest request) {

        return ticketService.assignTicket(
                id,
                request.getAgentId()
        );
    }

    @PatchMapping("/{id}/status")
    public TicketResponse updateTicketStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTicketStatusRequest request) {

        return ticketService.updateTicketStatus(
                id,
                request.getStatus()
        );
    }

}
