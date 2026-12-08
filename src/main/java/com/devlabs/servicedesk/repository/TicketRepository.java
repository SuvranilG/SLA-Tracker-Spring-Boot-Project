
package com.devlabs.servicedesk.repository;

import com.devlabs.servicedesk.entity.Ticket;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TicketRepository
        extends JpaRepository<Ticket, Long> {

    @Query("""
        SELECT t FROM Ticket t
        WHERE (:status IS NULL OR t.status = :status)
        AND (:priority IS NULL OR t.priority = :priority)
        """)
    Page<Ticket> searchTickets(
            @Param("status") String status,
            @Param("priority") String priority,
            Pageable pageable
    );

    @Query("""
    SELECT t FROM Ticket t
    WHERE t.createdBy.id = :userId
    AND (:status IS NULL OR t.status = :status)
    AND (:priority IS NULL OR t.priority = :priority)
    """)
    Page<Ticket> searchEmployeeTickets(
            @Param("userId") Long userId,
            @Param("status") String status,
            @Param("priority") String priority,
            Pageable pageable
    );

    List<Ticket> findByCreatedById(Long userId);
}
