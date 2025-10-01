package com.foodordering.controller;

import com.foodordering.entity.Order;
import com.foodordering.entity.OrderStatus;
import com.foodordering.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/orders")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    @GetMapping
    public String listOrders(@RequestParam(required = false) String search,
                           @RequestParam(required = false) String status,
                           Model model) {
        List<Order> orders;
        
        if (search != null && !search.trim().isEmpty()) {
            orders = orderService.searchOrders(search);
        } else if (status != null && !status.trim().isEmpty()) {
            try {
                OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
                orders = orderService.getOrdersByStatus(orderStatus);
            } catch (IllegalArgumentException e) {
                orders = orderService.getAllOrders();
            }
        } else {
            orders = orderService.getAllOrders();
        }
        
        model.addAttribute("orders", orders);
        model.addAttribute("search", search);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("orderStatuses", OrderStatus.values());
        
        return "orders/list";
    }
    
    @GetMapping("/{id}")
    public String viewOrder(@PathVariable Long id, Model model) {
        Optional<Order> orderOpt = orderService.getOrderById(id);
        if (orderOpt.isPresent()) {
            model.addAttribute("order", orderOpt.get());
            return "orders/view";
        }
        return "redirect:/orders";
    }
    
    @GetMapping("/select")
    public String selectOrder(@RequestParam(required = false) String search, Model model) {
        List<Order> orders;
        
        if (search != null && !search.trim().isEmpty()) {
            orders = orderService.searchOrders(search);
        } else {
            orders = orderService.getAllOrders();
        }
        
        model.addAttribute("orders", orders);
        model.addAttribute("search", search);
        
        return "orders/select";
    }
}
