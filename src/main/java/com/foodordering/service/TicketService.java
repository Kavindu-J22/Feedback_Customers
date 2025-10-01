package com.foodordering.service;

import com.foodordering.entity.Priority;
import com.foodordering.entity.Ticket;
import com.foodordering.entity.TicketStatus;
import com.foodordering.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TicketService {
    
    @Autowired
    private TicketRepository ticketRepository;
    
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAllOrderByPriorityAndCreatedAt();
    }
    
    public Optional<Ticket> getTicketById(Long id) {
        return ticketRepository.findById(id);
    }
    
    public Ticket saveTicket(Ticket ticket) {
        return ticketRepository.save(ticket);
    }
    
    public Ticket updateTicket(Ticket ticket) {
        return ticketRepository.save(ticket);
    }
    
    public void deleteTicket(Long id) {
        ticketRepository.deleteById(id);
    }
    
    public List<Ticket> getTicketsByStatus(TicketStatus status) {
        return ticketRepository.findByStatus(status);
    }
    
    public List<Ticket> getTicketsByPriority(Priority priority) {
        return ticketRepository.findByPriority(priority);
    }
    
    public List<Ticket> getTicketsByCategoryId(Long categoryId) {
        return ticketRepository.findByCategoryId(categoryId);
    }
    
    public List<Ticket> getTicketsByCustomerId(Long customerId) {
        return ticketRepository.findByCustomerId(customerId);
    }
    
    public List<Ticket> getTicketsByOrderId(Long orderId) {
        return ticketRepository.findByOrderId(orderId);
    }
    
    public List<Ticket> searchTickets(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllTickets();
        }
        return ticketRepository.searchTickets(keyword.trim());
    }
    
    public List<Ticket> searchTicketsByStatus(TicketStatus status, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getTicketsByStatus(status);
        }
        return ticketRepository.searchTicketsByStatus(status, keyword.trim());
    }
    
    public List<Ticket> searchTicketsByCategory(Long categoryId, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getTicketsByCategoryId(categoryId);
        }
        return ticketRepository.searchTicketsByCategory(categoryId, keyword.trim());
    }
    
    public List<Ticket> searchTicketsByPriority(Priority priority, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getTicketsByPriority(priority);
        }
        return ticketRepository.searchTicketsByPriority(priority, keyword.trim());
    }
    
    public List<Ticket> getTicketsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return ticketRepository.findByCreatedAtBetween(startDate, endDate);
    }
    
    public Long getTotalTicketsCount() {
        return ticketRepository.countAllTickets();
    }
    
    public Long getTicketsCountByStatus(TicketStatus status) {
        return ticketRepository.countByStatus(status);
    }
    
    public Long getOpenTicketsCount() {
        return ticketRepository.countOpenTickets();
    }
    
    public Long getResolvedTicketsCount() {
        return ticketRepository.countResolvedTickets();
    }
    
    public Long getInProgressTicketsCount() {
        return ticketRepository.countInProgressTickets();
    }
    
    public List<Object[]> getTicketsCountByCategory() {
        return ticketRepository.countTicketsByCategory();
    }
    
    public List<Object[]> getTop5CustomersByTicketCount() {
        return ticketRepository.findTop5CustomersByTicketCount();
    }
    
    public Ticket updateTicketStatus(Long ticketId, TicketStatus newStatus) {
        Optional<Ticket> ticketOpt = getTicketById(ticketId);
        if (ticketOpt.isPresent()) {
            Ticket ticket = ticketOpt.get();
            ticket.setStatus(newStatus);
            return saveTicket(ticket);
        }
        throw new RuntimeException("Ticket not found with id: " + ticketId);
    }
    
    public boolean canEditTicket(Long ticketId) {
        Optional<Ticket> ticketOpt = getTicketById(ticketId);
        return ticketOpt.isPresent() && ticketOpt.get().canBeEdited();
    }
}
