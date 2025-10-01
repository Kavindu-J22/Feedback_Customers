package com.foodordering.repository;

import com.foodordering.entity.TicketReply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TicketReplyRepository extends JpaRepository<TicketReply, Long> {
    
    List<TicketReply> findByTicketId(Long ticketId);
    
    List<TicketReply> findByTicketIdOrderByCreatedAtAsc(Long ticketId);
    
    List<TicketReply> findByAuthor(String author);
    
    List<TicketReply> findByIsCustomerReply(Boolean isCustomerReply);
    
    @Query("SELECT tr FROM TicketReply tr WHERE tr.ticket.id = :ticketId AND tr.isCustomerReply = :isCustomerReply ORDER BY tr.createdAt ASC")
    List<TicketReply> findByTicketIdAndIsCustomerReply(@Param("ticketId") Long ticketId, @Param("isCustomerReply") Boolean isCustomerReply);
    
    @Query("SELECT COUNT(tr) FROM TicketReply tr WHERE tr.ticket.id = :ticketId")
    Long countByTicketId(@Param("ticketId") Long ticketId);
}
