package com.safekitchen.controller;

import com.safekitchen.model.Role;
import com.safekitchen.model.User;
import com.safekitchen.service.CleaningService;
import com.safekitchen.service.StockService;
import com.safekitchen.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// Home redirect and My Records page (all roles)
@Controller
public class DashboardController {

    private final UserService userService;
    private final StockService stockService;
    private final CleaningService cleaningService;

    // Spring gives us the services
    public DashboardController(UserService userService,
                               StockService stockService,
                               CleaningService cleaningService) {
        this.userService = userService;
        this.stockService = stockService;
        this.cleaningService = cleaningService;
    }

    // Home and /dashboard: send each role to its own home page
    @GetMapping("/dashboard")
    public String dashboard(Authentication auth) {
        User user = userService.findByEmail(auth.getName());
        if (user.getRole() == Role.OFFICER) return "redirect:/officer/hotels";
        if (user.getRole() == Role.MANAGER) return "redirect:/manager/dashboard";
        return "redirect:/staff/dashboard";
    }

    // My Records: own stock and own cleaning logs
    @GetMapping("/my-records")
    public String myRecords(Authentication auth, Model model) {
        User user = userService.findByEmail(auth.getName());
        model.addAttribute("user", user);
        model.addAttribute("stock", stockService.addedBy(user.getId()));
        model.addAttribute("logs", cleaningService.listByUser(user.getId()));
        return "my-records";
    }
}
