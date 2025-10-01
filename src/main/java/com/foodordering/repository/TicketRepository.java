package com.foodordering.repository;

import com.foodordering.entity.Priority;
import com.foodordering.entity.Ticket;
import com.foodordering.entity.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    
    List<Ticket> findByStatus(TicketStatus status);
    
    List<Ticket> findByPriority(Priority priority);
    
    List<Ticket> findByCategoryId(Long categoryId);
    
    List<Ticket> findByCustomerId(Long customerId);
    
    List<Ticket> findByOrderId(Long orderId);
    
    @Query("SELECT t FROM Ticket t WHERE " +
           "LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.customer.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.order.orderNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Ticket> searchTickets(@Param("keyword") String keyword);
    
    @Query("SELECT t FROM Ticket t WHERE t.status = :status AND " +
           "(LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Ticket> searchTicketsByStatus(@Param("status") TicketStatus status, @Param("keyword") String keyword);
    
    @Query("SELECT t FROM Ticket t WHERE t.category.id = :categoryId AND " +
           "(LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Ticket> searchTicketsByCategory(@Param("categoryId") Long categoryId, @Param("keyword") String keyword);
    
    @Query("SELECT t FROM Ticket t WHERE t.priority = :priority AND " +
           "(LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Ticket> searchTicketsByPriority(@Param("priority") Priority priority, @Param("keyword") String keyword);
    
    @Query("SELECT t FROM Ticket t ORDER BY " +
           "CASE t.priority " +
           "WHEN 'CRITICAL' THEN 1 " +
           "WHEN 'URGENT' THEN 2 " +
           "WHEN 'HIGH' THEN 3 " +
           "WHEN 'MEDIUM' THEN 4 " +
           "WHEN 'LOW' THEN 5 " +
           "END, t.createdAt DESC")
    List<Ticket> findAllOrderByPriorityAndCreatedAt();
    
    @Query("SELECT t FROM Ticket t WHERE t.createdAt BETWEEN :startDate AND :endDate")
    List<Ticket> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(t) FROM Ticket t")
    Long countAllTickets();
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.status = :status")
    Long countByStatus(@Param("status") TicketStatus status);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.status = 'OPEN'")
    Long countOpenTickets();
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.status = 'RESOLVED'")
    Long countResolvedTickets();
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.status = 'IN_PROGRESS'")
    Long countInProgressTickets();
    
    @Query("SELECT t.category.name, COUNT(t) FROM Ticket t GROUP BY t.category.id, t.category.name ORDER BY COUNT(t) DESC")
    List<Object[]> countTicketsByCategory();
    
    @Query("SELECT t.customer.name, COUNT(t) FROM Ticket t GROUP BY t.customer.id, t.customer.name ORDER BY COUNT(t) DESC LIMIT 5")
    List<Object[]> findTop5CustomersByTicketCount();
}
