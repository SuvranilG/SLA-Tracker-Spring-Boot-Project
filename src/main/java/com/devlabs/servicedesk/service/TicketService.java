

package com.devlabs.servicedesk.service;

import com.devlabs.servicedesk.entity.*;
import com.devlabs.servicedesk.repository.TicketRepository;

import com.devlabs.servicedesk.dto.TicketResponse;

import com.devlabs.servicedesk.dto.TicketSummary;

import com.devlabs.servicedesk.dto.TicketPageResponse;

import com.devlabs.servicedesk.exception.TicketNotFoundException;
import com.devlabs.servicedesk.repository.UserAccountRepository;
import org.springframework.data.domain.Page;

import org.springframework.data.domain.PageRequest;

import org.springframework.data.domain.Pageable;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

import java.util.List;
import java.util.Set;

@Service

public class TicketService
{

    private final TicketRepository ticketRepository;
    private final UserAccountRepository userAccountRepository;

    public TicketService(TicketRepository ticketRepository, UserAccountRepository userAccountRepository) {

        this.ticketRepository = ticketRepository;

        this.userAccountRepository = userAccountRepository;
    }

    // Create ticket

    public TicketResponse createTicket(

            String title,

            String description,

            String priority) {

        UserAccount currentUser = getCurrentUser();

        if (currentUser.getRole() != Role.EMPLOYEE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only employees can create tickets"
            );
        }

        Ticket ticket = new Ticket();

        ticket.setTitle(title);

        ticket.setDescription(description);

//        ticket.setPriority(String.valueOf(Priority.HIGH));

        validatePriority(priority);

        if (priority == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Priority is required"
            );
        }

        ticket.setPriority(priority);

        ticket.setStatus(String.valueOf(TicketStatus.OPEN));

        ticket.setCreatedAt(LocalDateTime.now());

        ticket.setCreatedBy(currentUser);
        ticket.setAssignedTo(null);

        Ticket savedTicket = ticketRepository.save(ticket);

        return new TicketResponse(savedTicket);

//        return mapToResponse(savedTicket);

    }

    // Get ticket by ID

    public TicketResponse getTicketById(Long id) {

        Ticket ticket = ticketRepository.findById(id)

                .orElseThrow(() ->

                        new TicketNotFoundException(

                                "Ticket not found with ID: " + id

                        )

                );

        return new TicketResponse(ticket);

    }

    // Filter and paginate tickets

    public TicketPageResponse getTickets(

            String status,

            String priority,

            int page,

            int size) {

        validateStatus(status);
        validatePriority(priority);

        if (page < 0) {

            throw new IllegalArgumentException(

                    "Page number cannot be negative"

            );

        }

        if (size < 1 || size > 100) {

            throw new IllegalArgumentException(

                    "Page size must be between 1 and 100"

            );

        }



        Pageable pageable = PageRequest.of(

                page,

                size,

                Sort.by(

                        Sort.Order.desc("createdAt"),

                        Sort.Order.desc("id")

                )

        );

        Page<Ticket> ticketPage =

                ticketRepository.searchTickets(

                        status,

                        priority,

                        pageable

                );

        List<TicketSummary> items = ticketPage.getContent()

                .stream()

                .map(TicketSummary::new)

                .toList();

        return new TicketPageResponse(

                ticketPage.getNumber(),

                ticketPage.getSize(),

                ticketPage.getTotalElements(),

                items

        );

    }



    private void validateStatus(String status) {

        if (status != null &&
                !Set.of("OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED").contains(status)) {

            throw new IllegalArgumentException(
                    "Invalid status. Allowed values are OPEN, IN_PROGRESS, RESOLVED"
            );
        }
    }

    private void validatePriority(String priority) {

        if (priority != null &&
                !Set.of("LOW", "MEDIUM", "HIGH").contains(priority)) {

            throw new IllegalArgumentException(
                    "Invalid priority. Allowed values are LOW, MEDIUM, HIGH"
            );
        }
    }

    private UserAccount getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User is not authenticated"
            );
        }

        String username = authentication.getName();

        return userAccountRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Authenticated user not found"
                        )
                );
    }

} 