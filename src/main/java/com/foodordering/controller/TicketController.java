package com.foodordering.controller;

import com.foodordering.entity.*;
import com.foodordering.service.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/tickets")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private TicketReplyService ticketReplyService;

    @GetMapping
    public String listTickets(@RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) Long categoryId,
            Model model) {
        List<Ticket> tickets;

        if (search != null && !search.trim().isEmpty()) {
            if (status != null && !status.trim().isEmpty()) {
                try {
                    TicketStatus ticketStatus = TicketStatus.valueOf(status.toUpperCase());
                    tickets = ticketService.searchTicketsByStatus(ticketStatus, search);
                } catch (IllegalArgumentException e) {
                    tickets = ticketService.searchTickets(search);
                }
            } else if (priority != null && !priority.trim().isEmpty()) {
                try {
                    Priority ticketPriority = Priority.valueOf(priority.toUpperCase());
                    tickets = ticketService.searchTicketsByPriority(ticketPriority, search);
                } catch (IllegalArgumentException e) {
                    tickets = ticketService.searchTickets(search);
                }
            } else if (categoryId != null) {
                tickets = ticketService.searchTicketsByCategory(categoryId, search);
            } else {
                tickets = ticketService.searchTickets(search);
            }
        } else {
            if (status != null && !status.trim().isEmpty()) {
                try {
                    TicketStatus ticketStatus = TicketStatus.valueOf(status.toUpperCase());
                    tickets = ticketService.getTicketsByStatus(ticketStatus);
                } catch (IllegalArgumentException e) {
                    tickets = ticketService.getAllTickets();
                }
            } else if (priority != null && !priority.trim().isEmpty()) {
                try {
                    Priority ticketPriority = Priority.valueOf(priority.toUpperCase());
                    tickets = ticketService.getTicketsByPriority(ticketPriority);
                } catch (IllegalArgumentException e) {
                    tickets = ticketService.getAllTickets();
                }
            } else if (categoryId != null) {
                tickets = ticketService.getTicketsByCategoryId(categoryId);
            } else {
                tickets = ticketService.getAllTickets();
            }
        }

        model.addAttribute("tickets", tickets);
        model.addAttribute("search", search);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedPriority", priority);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("ticketStatuses", TicketStatus.values());
        model.addAttribute("priorities", Priority.values());
        model.addAttribute("categories", categoryService.getAllCategories());

        return "tickets/list";
    }

    @GetMapping("/create")
    public String createTicketForm(@RequestParam(required = false) Long orderId, Model model) {
        Ticket ticket = new Ticket();

        if (orderId != null) {
            Optional<Order> orderOpt = orderService.getOrderById(orderId);
            if (orderOpt.isPresent()) {
                Order order = orderOpt.get();
                ticket.setOrder(order);
                ticket.setCustomer(order.getCustomer());
            }
        }

        model.addAttribute("ticket", ticket);
        model.addAttribute("orders", orderService.getAllOrders());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("customers", customerService.getAllCustomers());
        model.addAttribute("priorities", Priority.values());

        return "tickets/create";
    }

    @PostMapping("/create")
    public String createTicket(@Valid @ModelAttribute Ticket ticket,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("orders", orderService.getAllOrders());
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("customers", customerService.getAllCustomers());
            model.addAttribute("priorities", Priority.values());
            return "tickets/create";
        }

        try {
            ticketService.saveTicket(ticket);
            redirectAttributes.addFlashAttribute("successMessage", "Ticket created successfully!");
            return "redirect:/tickets";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error creating ticket: " + e.getMessage());
            model.addAttribute("orders", orderService.getAllOrders());
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("customers", customerService.getAllCustomers());
            model.addAttribute("priorities", Priority.values());
            return "tickets/create";
        }
    }

    @GetMapping("/{id}")
    public String viewTicket(@PathVariable Long id, Model model) {
        Optional<Ticket> ticketOpt = ticketService.getTicketById(id);
        if (ticketOpt.isPresent()) {
            Ticket ticket = ticketOpt.get();
            List<TicketReply> replies = ticketReplyService.getRepliesByTicketId(id);

            model.addAttribute("ticket", ticket);
            model.addAttribute("replies", replies);
            model.addAttribute("newReply", new TicketReply());
            model.addAttribute("canEdit", ticket.canBeEdited());

            return "tickets/view";
        }
        return "redirect:/tickets";
    }

    @GetMapping("/{id}/edit")
    public String editTicketForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Ticket> ticketOpt = ticketService.getTicketById(id);
        if (ticketOpt.isPresent()) {
            Ticket ticket = ticketOpt.get();

            if (!ticket.canBeEdited()) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "This ticket cannot be edited as it's already in progress or resolved.");
                return "redirect:/tickets/" + id;
            }

            model.addAttribute("ticket", ticket);
            model.addAttribute("orders", orderService.getAllOrders());
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("customers", customerService.getAllCustomers());
            model.addAttribute("priorities", Priority.values());

            return "tickets/edit";
        }
        return "redirect:/tickets";
    }

    @PostMapping("/{id}/edit")
    public String editTicket(@PathVariable Long id,
            @Valid @ModelAttribute Ticket ticket,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("orders", orderService.getAllOrders());
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("customers", customerService.getAllCustomers());
            model.addAttribute("priorities", Priority.values());
            return "tickets/edit";
        }

        try {
            Optional<Ticket> existingTicketOpt = ticketService.getTicketById(id);
            if (existingTicketOpt.isPresent()) {
                Ticket existingTicket = existingTicketOpt.get();

                if (!existingTicket.canBeEdited()) {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "This ticket cannot be edited as it's already in progress or resolved.");
                    return "redirect:/tickets/" + id;
                }

                // Update only editable fields
                existingTicket.setTitle(ticket.getTitle());
                existingTicket.setDescription(ticket.getDescription());
                existingTicket.setPriority(ticket.getPriority());
                existingTicket.setCategory(ticket.getCategory());

                ticketService.saveTicket(existingTicket);
                redirectAttributes.addFlashAttribute("successMessage", "Ticket updated successfully!");
                return "redirect:/tickets/" + id;
            }
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error updating ticket: " + e.getMessage());
            model.addAttribute("orders", orderService.getAllOrders());
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("customers", customerService.getAllCustomers());
            model.addAttribute("priorities", Priority.values());
            return "tickets/edit";
        }

        return "redirect:/tickets";
    }

    @PostMapping("/{id}/status")
    public String updateTicketStatus(@PathVariable Long id,
            @RequestParam String status,
            RedirectAttributes redirectAttributes) {
        try {
            TicketStatus newStatus = TicketStatus.valueOf(status.toUpperCase());
            ticketService.updateTicketStatus(id, newStatus);
            redirectAttributes.addFlashAttribute("successMessage", "Ticket status updated successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid status provided.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating ticket status: " + e.getMessage());
        }

        return "redirect:/tickets/" + id;
    }

    @PostMapping("/{id}/reply")
    public String addReply(@PathVariable Long id,
            @RequestParam String content,
            @RequestParam String author,
            @RequestParam(defaultValue = "false") Boolean isCustomerReply,
            RedirectAttributes redirectAttributes) {
        try {
            Optional<Ticket> ticketOpt = ticketService.getTicketById(id);
            if (ticketOpt.isPresent()) {
                TicketReply reply = new TicketReply(ticketOpt.get(), content, author, isCustomerReply);
                ticketReplyService.saveReply(reply);
                redirectAttributes.addFlashAttribute("successMessage", "Reply added successfully!");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Ticket not found.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error adding reply: " + e.getMessage());
        }

        return "redirect:/tickets/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteTicket(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            ticketService.deleteTicket(id);
            redirectAttributes.addFlashAttribute("successMessage", "Ticket deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting ticket: " + e.getMessage());
        }

        return "redirect:/tickets";
    }
}
