
package com.devlabs.servicedesk.dto;

import com.devlabs.servicedesk.entity.Ticket;
import java.time.LocalDateTime;

public class TicketSummary {

    private Long id;
    private String title;
    private String priority;
    private String status;
    private LocalDateTime dueAt;
    private Long assignedToId;
    private String assignedToUsername;

    public TicketSummary(Ticket ticket) {
        this.id = ticket.getId();
        this.title = ticket.getTitle();
        this.priority = ticket.getPriority();
        this.status = ticket.getStatus();

//        this.assigneeId = ticket.getAssignedTo() != null
//                ? ticket.getAssignedTo().getId()
//                : null;
//
//        this.dueAt = null;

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

    public String getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getDueAt() {
        return dueAt;
    }

    public Long getAssignedToId() {
        return assignedToId;
    }

    public String getAssignedToUsername() {
        return assignedToUsername;
    }
}
