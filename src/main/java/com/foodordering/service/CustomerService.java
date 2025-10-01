package com.foodordering.service;

import com.foodordering.entity.Customer;
import com.foodordering.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CustomerService {
    
    @Autowired
    private CustomerRepository customerRepository;
    
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
    
    public Optional<Customer> getCustomerById(Long id) {
        return customerRepository.findById(id);
    }
    
    public Optional<Customer> getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email);
    }
    
    public Customer saveCustomer(Customer customer) {
        return customerRepository.save(customer);
    }
    
    public Customer updateCustomer(Customer customer) {
        return customerRepository.save(customer);
    }
    
    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }
    
    public List<Customer> searchCustomers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllCustomers();
        }
        return customerRepository.searchCustomers(keyword.trim());
    }
    
    public List<Customer> getCustomersByName(String name) {
        return customerRepository.findByNameContainingIgnoreCase(name);
    }
    
    public List<Customer> getTopCustomersByTicketCount() {
        return customerRepository.findTopCustomersByTicketCount();
    }
    
    public List<Customer> getTop5CustomersByTicketCount() {
        return customerRepository.findTop5CustomersByTicketCount();
    }
    
    public boolean existsByEmail(String email) {
        return customerRepository.existsByEmail(email);
    }
    
    public Customer createCustomerIfNotExists(String name, String email, String phone, String address) {
        Optional<Customer> existingCustomer = getCustomerByEmail(email);
        if (existingCustomer.isPresent()) {
            return existingCustomer.get();
        }
        
        Customer newCustomer = new Customer(name, email, phone, address);
        return saveCustomer(newCustomer);
    }
}
