
package com.devlabs.servicedesk.dto;

import com.devlabs.servicedesk.entity.Ticket;
import java.time.LocalDateTime;

public class TicketResponse {

    private Long id;
    private String title;
    private String description;
    private String priority;
    private String status;
    private LocalDateTime createdAt;
    private Long assignedToId;
    private String assignedToUsername;

    public TicketResponse() {
    }

    // Convert Ticket Entity into TicketResponse DTO
    public TicketResponse(Ticket ticket) {
        this.id = ticket.getId();
        this.title = ticket.getTitle();
        this.description = ticket.getDescription();
        this.priority = ticket.getPriority();
        this.status = ticket.getStatus();
        this.createdAt = ticket.getCreatedAt();

        if (ticket.getAssignedTo() != null) {

            this.assignedToId =
                    ticket.getAssignedTo().getId();

            this.assignedToUsername =
                    ticket.getAssignedTo().getUsername();
        }
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
