package com.foodordering.service;

import com.foodordering.entity.TicketStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsService {
    
    @Autowired
    private TicketService ticketService;
    
    @Autowired
    private CustomerService customerService;
    
    @Autowired
    private CategoryService categoryService;
    
    public Map<String, Object> getOverviewStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // Total tickets
        Long totalTickets = ticketService.getTotalTicketsCount();
        stats.put("totalTickets", totalTickets);
        
        // Tickets by status
        Long openTickets = ticketService.getOpenTicketsCount();
        Long inProgressTickets = ticketService.getInProgressTicketsCount();
        Long resolvedTickets = ticketService.getResolvedTicketsCount();
        Long closedTickets = ticketService.getTicketsCountByStatus(TicketStatus.CLOSED);
        
        stats.put("openTickets", openTickets);
        stats.put("inProgressTickets", inProgressTickets);
        stats.put("resolvedTickets", resolvedTickets);
        stats.put("closedTickets", closedTickets);
        
        // Calculate percentages
        if (totalTickets > 0) {
            stats.put("openTicketsPercentage", Math.round((openTickets * 100.0) / totalTickets));
            stats.put("inProgressTicketsPercentage", Math.round((inProgressTickets * 100.0) / totalTickets));
            stats.put("resolvedTicketsPercentage", Math.round((resolvedTickets * 100.0) / totalTickets));
            stats.put("closedTicketsPercentage", Math.round((closedTickets * 100.0) / totalTickets));
        } else {
            stats.put("openTicketsPercentage", 0);
            stats.put("inProgressTicketsPercentage", 0);
            stats.put("resolvedTicketsPercentage", 0);
            stats.put("closedTicketsPercentage", 0);
        }
        
        // Tickets per category
        List<Object[]> ticketsByCategory = ticketService.getTicketsCountByCategory();
        stats.put("ticketsByCategory", ticketsByCategory);
        
        // Top 5 customers by ticket count
        List<Object[]> topCustomers = ticketService.getTop5CustomersByTicketCount();
        stats.put("topCustomers", topCustomers);
        
        return stats;
    }
    
    public Map<String, Long> getTicketStatusCounts() {
        Map<String, Long> statusCounts = new HashMap<>();
        
        statusCounts.put("OPEN", ticketService.getOpenTicketsCount());
        statusCounts.put("IN_PROGRESS", ticketService.getInProgressTicketsCount());
        statusCounts.put("RESOLVED", ticketService.getResolvedTicketsCount());
        statusCounts.put("CLOSED", ticketService.getTicketsCountByStatus(TicketStatus.CLOSED));
        
        return statusCounts;
    }
    
    public List<Object[]> getCategoryStatistics() {
        return ticketService.getTicketsCountByCategory();
    }
    
    public List<Object[]> getTopCustomersStatistics() {
        return ticketService.getTop5CustomersByTicketCount();
    }
}
