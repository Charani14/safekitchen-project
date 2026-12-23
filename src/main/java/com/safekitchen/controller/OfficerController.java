package com.safekitchen.controller;

import com.safekitchen.dto.HotelForm;
import com.safekitchen.dto.RaidForm;
import com.safekitchen.model.ApprovalStatus;
import com.safekitchen.model.Hotel;
import com.safekitchen.model.Review;
import com.safekitchen.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

// Officer pages: hotel approvals, hotel list, full hotel profile and inspection decision
@Controller
@RequestMapping("/officer/hotels")
public class OfficerController {

    private final HotelService hotelService;
    private final StockService stockService;
    private final CleaningService cleaningService;
    private final UserService userService;
    private final ReviewService reviewService;
    private final DailyTrackingService dailyTrackingService;

    // Spring gives us the services
    public OfficerController(HotelService hotelService, StockService stockService,
                             CleaningService cleaningService, UserService userService,
                             ReviewService reviewService, DailyTrackingService dailyTrackingService) {
        this.hotelService = hotelService;
        this.stockService = stockService;
        this.cleaningService = cleaningService;
        this.userService = userService;
        this.reviewService = reviewService;
        this.dailyTrackingService = dailyTrackingService;
    }

    // Pending approvals (top) and approved / rejected hotels (list below)
    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        List<Hotel> all = hotelService.list(q);
        model.addAttribute("pending", all.stream()
                .filter(h -> h.getApprovalStatus() == ApprovalStatus.PENDING).toList());
        model.addAttribute("hotels", all.stream()
                .filter(h -> h.getApprovalStatus() != ApprovalStatus.PENDING).toList());
        model.addAttribute("q", q);
        return "officer/hotels";
    }

    // Approve a hotel registered by a manager
    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id) {
        hotelService.approveHotel(id);
        return "redirect:/officer/hotels?approved";
    }

    // Reject a hotel registration
    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id) {
        hotelService.rejectHotel(id);
        return "redirect:/officer/hotels?rejected";
    }

    // Full hotel profile: photo, rating, daily tracking, reviews, staff, stock, cleaning
    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        Hotel hotel = hotelService.find(id);
        List<Review> reviews = reviewService.listForHotel(id);
        double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
        model.addAttribute("hotel", hotel);
        model.addAttribute("staff", userService.staffOfHotel(id));
        model.addAttribute("stock", stockService.listForHotel(hotel, null, null));
        model.addAttribute("logs", cleaningService.listForHotel(id));
        model.addAttribute("reviews", reviews);
        model.addAttribute("reviewCount", reviews.size());
        model.addAttribute("average", avg);
        model.addAttribute("daily", dailyTrackingService.lastDays(hotel, 14));
        return "officer/hotel-details";
    }

    // Edit form, filled with current values
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Hotel hotel = hotelService.find(id);
        model.addAttribute("form", hotelService.toForm(hotel));
        model.addAttribute("editing", true);
        model.addAttribute("hotelId", id);
        return "officer/hotel-form";
    }

    // Save edited hotel
    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") HotelForm form,
                         BindingResult result, Model model) {
        model.addAttribute("editing", true);
        model.addAttribute("hotelId", id);
        if (result.hasErrors()) return "officer/hotel-form";
        try {
            hotelService.update(id, form);
        } catch (com.safekitchen.service.BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return "officer/hotel-form";
        }
        return "redirect:/officer/hotels/" + id;
    }

    // Delete hotel (service checks business rules)
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        hotelService.delete(id);
        return "redirect:/officer/hotels";
    }

    // Inspection form: remark, date and status decision
    @GetMapping("/{id}/raid")
    public String raidForm(@PathVariable Long id, Model model) {
        Hotel hotel = hotelService.find(id);
        RaidForm form = new RaidForm();
        form.setStatus(hotel.getStatus());
        form.setLastRaidDate(LocalDate.now());
        model.addAttribute("form", form);
        model.addAttribute("hotel", hotel);
        return "officer/raid-form";
    }

    // Save inspection decision
    @PostMapping("/{id}/raid")
    public String raid(@PathVariable Long id,
                       @Valid @ModelAttribute("form") RaidForm form,
                       BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("hotel", hotelService.find(id));
            return "officer/raid-form";
        }
        hotelService.raid(id, form);
        return "redirect:/officer/hotels/" + id;
    }
}
