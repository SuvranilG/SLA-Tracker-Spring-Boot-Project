
package com.devlabs.servicedesk.dto;

import java.util.List;

public class TicketPageResponse {

    private int page;
    private int size;
    private long totalElements;
    private List<TicketSummary> items;

    public TicketPageResponse(
            int page,
            int size,
            long totalElements,
            List<TicketSummary> items) {

        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.items = items;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public List<TicketSummary> getItems() {
        return items;
    }
}
