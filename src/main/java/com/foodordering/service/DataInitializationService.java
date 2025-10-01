package com.foodordering.service;

import com.foodordering.entity.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class DataInitializationService implements CommandLineRunner {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private TicketReplyService ticketReplyService;

    @Override
    public void run(String... args) throws Exception {
        initializeData();
    }

    private void initializeData() {
        // Check if data already exists
        if (customerService.getAllCustomers().size() > 0) {
            return; // Data already initialized
        }

        // Initialize Categories
        List<Category> categories = initializeCategories();

        // Initialize Customers
        List<Customer> customers = initializeCustomers();

        // Initialize Orders
        List<Order> orders = initializeOrders(customers);

        // Initialize Sample Tickets
        initializeSampleTickets(customers, orders, categories);
    }

    private List<Category> initializeCategories() {
        List<String[]> categoryData = Arrays.asList(
                new String[] { "Food Quality", "Issues related to food taste, freshness, or preparation" },
                new String[] { "Delivery", "Problems with delivery time, location, or delivery person" },
                new String[] { "Order Issues", "Wrong items, missing items, or order modifications" },
                new String[] { "Payment", "Payment processing, refunds, or billing issues" },
                new String[] { "Customer Service", "Issues with staff behavior or service quality" },
                new String[] { "Technical", "Website, app, or system-related problems" },
                new String[] { "General Inquiry", "General questions or feedback" });

        for (String[] data : categoryData) {
            categoryService.createCategoryIfNotExists(data[0], data[1]);
        }

        return categoryService.getAllCategories();
    }

    private List<Customer> initializeCustomers() {
        List<String[]> customerData = Arrays.asList(
                new String[] { "John Smith", "john.smith@email.com", "1234567890", "123 Main St, City, State" },
                new String[] { "Sarah Johnson", "sarah.johnson@email.com", "2345678901", "456 Oak Ave, City, State" },
                new String[] { "Michael Brown", "michael.brown@email.com", "3456789012", "789 Pine Rd, City, State" },
                new String[] { "Emily Davis", "emily.davis@email.com", "4567890123", "321 Elm St, City, State" },
                new String[] { "David Wilson", "david.wilson@email.com", "5678901234", "654 Maple Dr, City, State" },
                new String[] { "Lisa Anderson", "lisa.anderson@email.com", "6789012345", "987 Cedar Ln, City, State" },
                new String[] { "Robert Taylor", "robert.taylor@email.com", "7890123456", "147 Birch Ave, City, State" },
                new String[] { "Jennifer Martinez", "jennifer.martinez@email.com", "8901234567",
                        "258 Spruce St, City, State" });

        for (String[] data : customerData) {
            customerService.createCustomerIfNotExists(data[0], data[1], data[2], data[3]);
        }

        return customerService.getAllCustomers();
    }

    private List<Order> initializeOrders(List<Customer> customers) {
        List<Object[]> orderData = Arrays.asList(
                new Object[] { "ORD-001", customers.get(0), "Margherita Pizza", 2, new BigDecimal("15.99"),
                        "Extra cheese", "123 Main St, City, State" },
                new Object[] { "ORD-002", customers.get(1), "Chicken Burger", 1, new BigDecimal("12.50"), "No onions",
                        "456 Oak Ave, City, State" },
                new Object[] { "ORD-003", customers.get(2), "Caesar Salad", 1, new BigDecimal("9.99"),
                        "Dressing on the side", "789 Pine Rd, City, State" },
                new Object[] { "ORD-004", customers.get(3), "Spaghetti Carbonara", 1, new BigDecimal("14.75"), "",
                        "321 Elm St, City, State" },
                new Object[] { "ORD-005", customers.get(4), "Fish and Chips", 2, new BigDecimal("18.99"),
                        "Extra tartar sauce", "654 Maple Dr, City, State" },
                new Object[] { "ORD-006", customers.get(5), "Vegetable Stir Fry", 1, new BigDecimal("11.25"), "Spicy",
                        "987 Cedar Ln, City, State" },
                new Object[] { "ORD-007", customers.get(6), "BBQ Ribs", 1, new BigDecimal("22.99"), "Well done",
                        "147 Birch Ave, City, State" },
                new Object[] { "ORD-008", customers.get(7), "Chicken Tikka Masala", 2, new BigDecimal("16.50"),
                        "Medium spice", "258 Spruce St, City, State" });

        for (Object[] data : orderData) {
            Order order = new Order(
                    (String) data[0],
                    (Customer) data[1],
                    (String) data[2],
                    (Integer) data[3],
                    (BigDecimal) data[4],
                    (String) data[5],
                    (String) data[6]);
            order.setStatus(OrderStatus.DELIVERED);
            orderService.saveOrder(order);
        }

        return orderService.getAllOrders();
    }

    private void initializeSampleTickets(List<Customer> customers, List<Order> orders, List<Category> categories) {
        // Sample tickets with different priorities and statuses
        List<Object[]> ticketData = Arrays.asList(
                new Object[] { "Pizza arrived cold",
                        "The pizza I ordered was completely cold when it arrived. Very disappointing experience.",
                        Priority.HIGH, categories.get(0), customers.get(0), orders.get(0), TicketStatus.OPEN },
                new Object[] { "Wrong burger delivered",
                        "I ordered a chicken burger but received a beef burger instead. I'm vegetarian so couldn't eat it.",
                        Priority.URGENT, categories.get(2), customers.get(1), orders.get(1), TicketStatus.IN_PROGRESS },
                new Object[] { "Delivery was very late",
                        "My order was supposed to arrive at 7 PM but came at 8:30 PM. Food was cold by then.",
                        Priority.MEDIUM, categories.get(1), customers.get(2), orders.get(2), TicketStatus.RESOLVED },
                new Object[] { "Missing items in order",
                        "I ordered spaghetti with garlic bread but only received the spaghetti. Please refund for missing item.",
                        Priority.HIGH, categories.get(2), customers.get(3), orders.get(3), TicketStatus.OPEN },
                new Object[] { "Overcharged on my order",
                        "I was charged $25 but my order total should have been $18.99. Please check and refund the difference.",
                        Priority.CRITICAL, categories.get(3), customers.get(4), orders.get(4),
                        TicketStatus.IN_PROGRESS },
                new Object[] { "Rude delivery person",
                        "The delivery person was very rude and unprofessional. This is unacceptable service.",
                        Priority.MEDIUM, categories.get(4), customers.get(5), orders.get(5), TicketStatus.RESOLVED },
                new Object[] { "App crashed during payment",
                        "The mobile app crashed when I was trying to pay, but I was still charged. Need help with this.",
                        Priority.HIGH, categories.get(5), customers.get(6), orders.get(6), TicketStatus.OPEN },
                new Object[] { "Question about nutritional info",
                        "Can you provide detailed nutritional information for the Chicken Tikka Masala? I have dietary restrictions.",
                        Priority.LOW, categories.get(6), customers.get(7), orders.get(7), TicketStatus.RESOLVED });

        for (Object[] data : ticketData) {
            Ticket ticket = new Ticket(
                    (String) data[0],
                    (String) data[1],
                    (Priority) data[2],
                    (Category) data[3],
                    (Customer) data[4],
                    (Order) data[5]);
            ticket.setStatus((TicketStatus) data[6]);

            // Set created date to simulate different creation times
            LocalDateTime createdAt = LocalDateTime.now().minusDays((long) (Math.random() * 30));
            ticket.setCreatedAt(createdAt);

            if (ticket.getStatus() == TicketStatus.RESOLVED) {
                ticket.setResolvedAt(createdAt.plusHours((long) (Math.random() * 48)));
            }

            ticketService.saveTicket(ticket);

            // Add sample replies for some tickets
            if (ticket.getStatus() != TicketStatus.OPEN) {
                addSampleReplies(ticket);
            }
        }
    }

    private void addSampleReplies(Ticket ticket) {
        // Add a customer service reply
        TicketReply serviceReply = new TicketReply(
                ticket,
                "Thank you for contacting us. We are looking into your issue and will get back to you shortly.",
                "Customer Service Team",
                false);
        serviceReply.setCreatedAt(ticket.getCreatedAt().plusHours(2));
        ticketReplyService.saveReply(serviceReply);

        // Add a customer reply for some tickets
        if (Math.random() > 0.5) {
            TicketReply customerReply = new TicketReply(
                    ticket,
                    "Thank you for the quick response. I appreciate your help with this matter.",
                    ticket.getCustomer().getName(),
                    true);
            customerReply.setCreatedAt(ticket.getCreatedAt().plusHours(4));
            ticketReplyService.saveReply(customerReply);
        }

        // Add resolution reply for resolved tickets
        if (ticket.getStatus() == TicketStatus.RESOLVED) {
            TicketReply resolutionReply = new TicketReply(
                    ticket,
                    "We have resolved your issue. A refund has been processed and you should see it in your account within 3-5 business days. Thank you for your patience.",
                    "Support Manager",
                    false);
            resolutionReply.setCreatedAt(ticket.getResolvedAt().minusMinutes(30));
            ticketReplyService.saveReply(resolutionReply);
        }
    }
}
