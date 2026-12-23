package com.safekitchen.controller;

import com.safekitchen.dto.CleaningForm;
import com.safekitchen.dto.StockForm;
import com.safekitchen.model.*;
import com.safekitchen.service.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

// Staff pages: stock CRUD, tasks, cleaning logs
@Controller
@RequestMapping("/staff")
public class StaffController {

    private final UserService userService;
    private final StockService stockService;
    private final CleaningService cleaningService;

    // Spring gives us the services
    public StaffController(UserService userService, StockService stockService,
                           CleaningService cleaningService) {
        this.userService = userService;
        this.stockService = stockService;
        this.cleaningService = cleaningService;
    }

    // Dashboard = stock list with search, VEG/NONVEG filter and summary
    @GetMapping("/dashboard")
    public String dashboard(Authentication auth,
                            @RequestParam(required = false) String q,
                            @RequestParam(required = false) FoodType type,
                            Model model) {
        User me = userService.findByEmail(auth.getName());
        List<StockItem> items = stockService.listForHotel(me.getHotel(), q, type);
        // summary counts (only available items)
        List<StockItem> available = items.stream()
                .toList();
        model.addAttribute("hotel", me.getHotel());
        model.addAttribute("me", me);
        model.addAttribute("items", items);
        model.addAttribute("q", q);
        model.addAttribute("type", type);
        model.addAttribute("expired", available.stream().filter(StockItem::isExpired).count());
        model.addAttribute("expiring", available.stream().filter(StockItem::isExpiringSoon).count());
        model.addAttribute("tasks", stockService.openTasks(me));
        model.addAttribute("today", java.time.LocalDate.now());
        return "staff/dashboard";
    }

    // Staff marks an assigned task as done
    @PostMapping("/stock/{id}/task-done")
    public String taskDone(Authentication auth, @PathVariable Long id, RedirectAttributes redirect) {
        User me = userService.findByEmail(auth.getName());
        try {
            stockService.markTaskDone(id, me);
            redirect.addFlashAttribute("success", "Task marked done");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/staff/dashboard";
    }

    // Empty add stock form
    @GetMapping("/stock/new")
    public String newStock(Model model) {
        model.addAttribute("form", new StockForm());
        model.addAttribute("editing", false);
        return "staff/stock-form";
    }

    // Save new stock item
    @PostMapping("/stock/new")
    public String createStock(Authentication auth,
                              @Valid @ModelAttribute("form") StockForm form,
                              BindingResult result, Model model) {
        model.addAttribute("editing", false);
        if (result.hasErrors()) return "staff/stock-form";
        try {
            stockService.create(form, userService.findByEmail(auth.getName()));
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return "staff/stock-form";
        }
        return "redirect:/staff/dashboard";
    }

    // Edit form for stock item
    @GetMapping("/stock/{id}/edit")
    public String editStock(Authentication auth, @PathVariable Long id, Model model) {
        User me = userService.findByEmail(auth.getName());
        StockItem item = stockService.find(id, me.getHotel());
        model.addAttribute("form", stockService.toForm(item));
        model.addAttribute("editing", true);
        model.addAttribute("stockId", id);
        return "staff/stock-form";
    }

    // Save edited stock item
    @PostMapping("/stock/{id}/edit")
    public String updateStock(Authentication auth, @PathVariable Long id,
                              @Valid @ModelAttribute("form") StockForm form,
                              BindingResult result, Model model) {
        model.addAttribute("editing", true);
        model.addAttribute("stockId", id);
        if (result.hasErrors()) return "staff/stock-form";
        stockService.update(id, form, userService.findByEmail(auth.getName()));
        return "redirect:/staff/dashboard";
    }

    // Delete stock item
    @PostMapping("/stock/{id}/delete")
    public String deleteStock(Authentication auth, @PathVariable Long id) {
        stockService.delete(id, userService.findByEmail(auth.getName()));
        return "redirect:/staff/dashboard";
    }

    // Cleaning log list of the hotel
    @GetMapping("/cleaning")
    public String cleaningList(Authentication auth, Model model) {
        User me = userService.findByEmail(auth.getName());
        model.addAttribute("logs", cleaningService.listForHotel(me.getHotel().getId()));
        return "staff/cleaning-list";
    }

    // Empty cleaning form, date = today
    @GetMapping("/cleaning/new")
    public String cleaningForm(Model model) {
        CleaningForm form = new CleaningForm();
        form.setLogDate(LocalDate.now());
        model.addAttribute("form", form);
        return "staff/cleaning-form";
    }

    // Save cleaning entry
    @PostMapping("/cleaning/new")
    public String saveCleaning(Authentication auth,
                               @Valid @ModelAttribute("form") CleaningForm form,
                               BindingResult result, Model model) {
        if (result.hasErrors()) return "staff/cleaning-form";
        try {
            cleaningService.create(form, userService.findByEmail(auth.getName()));
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return "staff/cleaning-form";
        }
        return "redirect:/staff/cleaning";
    }
}
