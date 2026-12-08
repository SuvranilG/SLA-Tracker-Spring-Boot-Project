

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
import org.springframework.transaction.annotation.Transactional;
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

    // Get ticket by ID with role-based access

    public TicketResponse getTicketById(Long id) {

        // Step 1: Get currently logged-in user
        UserAccount currentUser = getCurrentUser();

        // Step 2: Find ticket
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() ->
                        new TicketNotFoundException(
                                "Ticket not found with ID: " + id
                        )
                );

        // Step 3: Check employee ownership
        if (currentUser.getRole() == Role.EMPLOYEE) {

            if (ticket.getCreatedBy() == null ||
                    !ticket.getCreatedBy().getId()
                            .equals(currentUser.getId())) {

                throw new TicketNotFoundException(
                        "Ticket not found with ID: " + id
                );
            }

        } else if (currentUser.getRole() != Role.AGENT &&
                currentUser.getRole() != Role.MANAGER) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied"
            );
        }

        // Step 4: Return ticket response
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

//        Page<Ticket> ticketPage =
//
//                ticketRepository.searchTickets(
//
//                        status,
//
//                        priority,
//
//                        pageable
//
//                );

        UserAccount currentUser = getCurrentUser();

        Page<Ticket> ticketPage;

        if (currentUser.getRole() == Role.EMPLOYEE) {

            // Employees see only their own tickets
            ticketPage = ticketRepository.searchEmployeeTickets(
                    currentUser.getId(),
                    status,
                    priority,
                    pageable
            );

        } else if (currentUser.getRole() == Role.AGENT ||
                currentUser.getRole() == Role.MANAGER) {

            // Agents and managers see all tickets
            ticketPage = ticketRepository.searchTickets(
                    status,
                    priority,
                    pageable
            );

        } else {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied"
            );
        }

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
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid status. Allowed values are OPEN, " +
                            "IN_PROGRESS, RESOLVED, CLOSED"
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

    @Transactional
    public TicketResponse claimTicket(Long ticketId) {

        // Step 1: Get logged-in user
        UserAccount currentUser = getCurrentUser();

        // Step 2: Verify AGENT role
        if (currentUser.getRole() != Role.AGENT) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only agents can claim tickets"
            );
        }

        // Step 3: Find ticket
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() ->
                        new TicketNotFoundException(
                                "Ticket not found with ID: " + ticketId
                        )
                );

        // Step 4: Check whether ticket is already assigned
        if (ticket.getAssignedTo() != null) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ticket is already assigned to an agent"
            );
        }

        // Step 5: Assign ticket to logged-in agent
        ticket.setAssignedTo(currentUser);

        // Step 6: Save changes
        Ticket savedTicket = ticketRepository.saveAndFlush(ticket);

        // Step 7: Return response
        return new TicketResponse(savedTicket);
    }

    @Transactional
    public TicketResponse assignTicket(
            Long ticketId,
            Long agentId) {

        // Step 1: Get logged-in user
        UserAccount currentUser = getCurrentUser();

        // Step 2: Verify MANAGER role
        if (currentUser.getRole() != Role.MANAGER) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only managers can assign tickets"
            );
        }

        // Step 3: Find ticket
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() ->
                        new TicketNotFoundException(
                                "Ticket not found with ID: " + ticketId
                        )
                );

        // Step 4: Find agent
        UserAccount agent = userAccountRepository.findById(agentId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Agent not found with ID: " + agentId
                        )
                );

        // Step 5: Verify agent role
        if (agent.getRole() != Role.AGENT) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ticket can only be assigned to an agent"
            );
        }

        // Step 6: Verify agent account is active
        if (!agent.isEnabled()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot assign ticket to a disabled agent"
            );
        }

        // Step 7: Assign ticket
        ticket.setAssignedTo(agent);

        // Step 8: Save ticket
        Ticket savedTicket = ticketRepository.saveAndFlush(ticket);

        // Step 9: Return response
        return new TicketResponse(savedTicket);
    }

    @Transactional
    public TicketResponse updateTicketStatus(
            Long ticketId,
            String status) {

        // Step 1: Get currently logged-in user
        UserAccount currentUser = getCurrentUser();

        // Step 2: Check role
        if (currentUser.getRole() != Role.AGENT &&
                currentUser.getRole() != Role.MANAGER) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to update ticket status"
            );
        }

        // Step 3: Find ticket
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() ->
                        new TicketNotFoundException(
                                "Ticket not found with ID: " + ticketId
                        )
                );

        // Step 4: Check agent ownership
        if (currentUser.getRole() == Role.AGENT) {

            if (ticket.getAssignedTo() == null ||
                    !ticket.getAssignedTo().getId()
                            .equals(currentUser.getId())) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You can update only tickets assigned to you"
                );
            }
        }

        // Step 5: Validate status
        if (status == null || status.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status is required"
            );
        }

        String normalizedStatus =
                status.trim().toUpperCase(java.util.Locale.ROOT);

        validateStatus(normalizedStatus);

        // Step 6: Update status
        ticket.setStatus(normalizedStatus);

        // Step 7: Save changes
        Ticket savedTicket = ticketRepository.saveAndFlush(ticket);

        // Step 8: Return response
        return new TicketResponse(savedTicket);
    }


} 