package com.foodordering.repository;

import com.foodordering.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    Optional<Customer> findByEmail(String email);
    
    List<Customer> findByNameContainingIgnoreCase(String name);
    
    @Query("SELECT c FROM Customer c WHERE " +
           "LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.phone) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Customer> searchCustomers(@Param("keyword") String keyword);
    
    @Query("SELECT c FROM Customer c JOIN c.tickets t GROUP BY c.id ORDER BY COUNT(t) DESC")
    List<Customer> findTopCustomersByTicketCount();
    
    @Query("SELECT c FROM Customer c JOIN c.tickets t GROUP BY c.id ORDER BY COUNT(t) DESC LIMIT 5")
    List<Customer> findTop5CustomersByTicketCount();
    
    boolean existsByEmail(String email);
}
