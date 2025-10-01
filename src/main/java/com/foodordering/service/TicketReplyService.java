package com.foodordering.service;

import com.foodordering.entity.TicketReply;
import com.foodordering.repository.TicketReplyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TicketReplyService {
    
    @Autowired
    private TicketReplyRepository ticketReplyRepository;
    
    public List<TicketReply> getAllReplies() {
        return ticketReplyRepository.findAll();
    }
    
    public Optional<TicketReply> getReplyById(Long id) {
        return ticketReplyRepository.findById(id);
    }
    
    public TicketReply saveReply(TicketReply reply) {
        return ticketReplyRepository.save(reply);
    }
    
    public TicketReply updateReply(TicketReply reply) {
        return ticketReplyRepository.save(reply);
    }
    
    public void deleteReply(Long id) {
        ticketReplyRepository.deleteById(id);
    }
    
    public List<TicketReply> getRepliesByTicketId(Long ticketId) {
        return ticketReplyRepository.findByTicketIdOrderByCreatedAtAsc(ticketId);
    }
    
    public List<TicketReply> getRepliesByAuthor(String author) {
        return ticketReplyRepository.findByAuthor(author);
    }
    
    public List<TicketReply> getCustomerReplies(Boolean isCustomerReply) {
        return ticketReplyRepository.findByIsCustomerReply(isCustomerReply);
    }
    
    public List<TicketReply> getRepliesByTicketAndType(Long ticketId, Boolean isCustomerReply) {
        return ticketReplyRepository.findByTicketIdAndIsCustomerReply(ticketId, isCustomerReply);
    }
    
    public Long getReplyCountByTicketId(Long ticketId) {
        return ticketReplyRepository.countByTicketId(ticketId);
    }
}
