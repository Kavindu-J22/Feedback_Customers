package com.foodordering.controller;

import com.foodordering.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@Controller
public class HomeController {
    
    @Autowired
    private StatisticsService statisticsService;
    
    @GetMapping("/")
    public String home() {
        return "redirect:/overview";
    }
    
    @GetMapping("/overview")
    public String overview(Model model) {
        Map<String, Object> statistics = statisticsService.getOverviewStatistics();
        model.addAttribute("statistics", statistics);
        return "overview";
    }
}
