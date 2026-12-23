package com.safekitchen.controller;

import com.safekitchen.dto.DutyForm;
import com.safekitchen.dto.HotelProfileForm;
import com.safekitchen.model.*;
import com.safekitchen.service.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

// Manager pages: dashboard, stock view, staff duty, work done, hotel profile
@Controller
@RequestMapping("/manager")
public class ManagerController {

    private final UserService userService;
    private final StockService stockService;
    private final CleaningService cleaningService;
    private final HotelService hotelService;
    private final ReviewService reviewService;
    private final DailyTrackingService dailyTrackingService;
    private final FileStorageService fileStorageService;

    // Spring gives us the services
    public ManagerController(UserService userService, StockService stockService,
                             CleaningService cleaningService,
                             HotelService hotelService, ReviewService reviewService,
                             DailyTrackingService dailyTrackingService,
                             FileStorageService fileStorageService) {
        this.userService = userService;
        this.stockService = stockService;
        this.cleaningService = cleaningService;
        this.hotelService = hotelService;
        this.reviewService = reviewService;
        this.dailyTrackingService = dailyTrackingService;
        this.fileStorageService = fileStorageService;
    }

    // Dashboard: counts and last 7 days of tracking
    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        User me = userService.findByEmail(auth.getName());
        Hotel hotel = me.getHotel();
        List<StockItem> available = stockService.listForHotel(hotel, null, null).stream()
                .toList();
        model.addAttribute("hotel", hotel);
        model.addAttribute("total", available.size());
        model.addAttribute("expired", available.stream().filter(StockItem::isExpired).count());
        model.addAttribute("expiring", available.stream().filter(StockItem::isExpiringSoon).count());
        model.addAttribute("staffCount", userService.staffOfHotel(hotel.getId()).size());
        model.addAttribute("todayLogs", cleaningService.forDay(hotel.getId(), LocalDate.now()).size());
        model.addAttribute("daily", dailyTrackingService.lastDays(hotel, 7));
        model.addAttribute("approval", hotel.getApprovalStatus());
        return "manager/dashboard";
    }

    // Stock list with search and VEG/NONVEG filter
    @GetMapping("/stock")
    public String stock(Authentication auth,
                        @RequestParam(required = false) String q,
                        @RequestParam(required = false) FoodType type,
                        Model model) {
        Hotel hotel = userService.findByEmail(auth.getName()).getHotel();
        model.addAttribute("items", stockService.listForHotel(hotel, q, type));
        model.addAttribute("staff", userService.staffOfHotel(hotel.getId()));
        model.addAttribute("actions", TaskAction.values());
        model.addAttribute("q", q);
        model.addAttribute("type", type);
        return "manager/stock";
    }

    // Save task action and staff assignment for one stock item
    @PostMapping("/stock/{id}/task")
    public String assignTask(@PathVariable Long id, Authentication auth,
                             @RequestParam(required = false) TaskAction taskAction,
                             @RequestParam(required = false) Long staffId,
                             RedirectAttributes redirect) {
        User me = userService.findByEmail(auth.getName());
        try {
            stockService.assignTask(id, taskAction, staffId, me);
            redirect.addFlashAttribute("success", "Task saved");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/manager/stock";
    }

    // Staff list of the hotel
    @GetMapping("/staff")
    public String staff(Authentication auth, Model model) {
        Hotel hotel = userService.findByEmail(auth.getName()).getHotel();
        model.addAttribute("staff", userService.staffOfHotel(hotel.getId()));
        return "manager/staff";
    }

    // Duty form for one staff
    @GetMapping("/staff/{id}/duty")
    public String dutyForm(@PathVariable Long id, Model model) {
        User staff = userService.findById(id);
        DutyForm form = new DutyForm();
        form.setDutyStart(staff.getDutyStart());
        form.setDutyEnd(staff.getDutyEnd());
        model.addAttribute("form", form);
        model.addAttribute("staff", staff);
        return "manager/duty-form";
    }

    // Save duty timing
    @PostMapping("/staff/{id}/duty")
    public String saveDuty(@PathVariable Long id, Authentication auth,
                           @Valid @ModelAttribute("form") DutyForm form,
                           BindingResult result, Model model) {
        User me = userService.findByEmail(auth.getName());
        if (result.hasErrors()) {
            model.addAttribute("staff", userService.findById(id));
            return "manager/duty-form";
        }
        try {
            userService.updateDuty(id, me.getHotel(), form.getDutyStart(), form.getDutyEnd());
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("staff", userService.findById(id));
            return "manager/duty-form";
        }
        return "redirect:/manager/staff";
    }

    // Work done by staff: cleaning logs and stock added
    @GetMapping("/work")
    public String work(Authentication auth, Model model) {
        Hotel hotel = userService.findByEmail(auth.getName()).getHotel();
        model.addAttribute("logs", cleaningService.listForHotel(hotel.getId()));
        model.addAttribute("items", stockService.listForHotel(hotel, null, null));
        return "manager/work";
    }

    // Hotel profile page: photo, description and reviews
    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        Hotel hotel = userService.findByEmail(auth.getName()).getHotel();
        HotelProfileForm form = new HotelProfileForm();
        form.setDescription(hotel.getDescription());
        model.addAttribute("form", form);
        addProfileModel(hotel, model);
        return "manager/profile";
    }

    // Save hotel profile (description and optional photo)
    @PostMapping("/profile")
    public String saveProfile(Authentication auth,
                              @Valid @ModelAttribute("form") HotelProfileForm form,
                              BindingResult result, Model model) throws IOException {
        Hotel hotel = userService.findByEmail(auth.getName()).getHotel();
        if (result.hasErrors()) {
            addProfileModel(hotel, model);
            return "manager/profile";
        }
        try {
            String path = fileStorageService.storeHotelImage(form.getImage());
            hotelService.updateProfile(hotel.getId(), form.getDescription(), path);
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            addProfileModel(hotel, model);
            return "manager/profile";
        }
        return "redirect:/manager/profile?saved";
    }

    // Shared: hotel, reviews, count and average for profile page
    private void addProfileModel(Hotel hotel, Model model) {
        List<Review> reviews = reviewService.listForHotel(hotel.getId());
        model.addAttribute("hotel", hotel);
        model.addAttribute("reviews", reviews);
        model.addAttribute("reviewCount", reviews.size());
        model.addAttribute("average", reviews.stream().mapToInt(Review::getRating).average().orElse(0.0));
    }
}
