package com.safekitchen.controller;

import com.safekitchen.dto.ReviewForm;
import com.safekitchen.model.Hotel;
import com.safekitchen.model.Review;
import com.safekitchen.service.HotelService;
import com.safekitchen.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Public pages: home with hotel cards, hotel page and review form (no login needed)
@Controller
public class PublicController {

    private final ReviewService reviewService;
    private final HotelService hotelService;

    // Spring gives us the services
    public PublicController(ReviewService reviewService, HotelService hotelService) {
        this.reviewService = reviewService;
        this.hotelService = hotelService;
    }

    // Home page: list of hotels with photo and rating
    @GetMapping("/")
    public String home(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("cards", reviewService.cards(q));
        model.addAttribute("q", q);
        return "public/home";
    }

    // One hotel: details, reviews and review form
    @GetMapping("/hotels/{id}")
    public String hotel(@PathVariable Long id,
                        @RequestParam(required = false) String reviewed,
                        Model model) {
        loadHotel(id, model);
        if (!model.containsAttribute("reviewForm")) {
            model.addAttribute("reviewForm", new ReviewForm());
        }
        model.addAttribute("reviewed", reviewed != null);
        return "public/hotel";
    }

    // Save a review from the public form
    @PostMapping("/hotels/{id}/reviews")
    public String addReview(@PathVariable Long id,
                            @Valid @ModelAttribute("reviewForm") ReviewForm form,
                            BindingResult result, Model model) {
        if (result.hasErrors()) {
            loadHotel(id, model);
            model.addAttribute("reviewed", false);
            return "public/hotel";
        }
        reviewService.add(id, form);
        // PRG pattern: redirect so refresh does not post again
        return "redirect:/hotels/" + id + "?reviewed";
    }

    // Shared: put hotel, reviews, average and count in the model
    private void loadHotel(Long id, Model model) {
        Hotel hotel = hotelService.find(id);
        // hotels not approved by officer are not public
        if (hotel.getApprovalStatus() != com.safekitchen.model.ApprovalStatus.APPROVED) {
            throw new com.safekitchen.service.BusinessException("This hotel is not available");
        }
        List<Review> reviews = reviewService.listForHotel(id);
        double avg = reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
        model.addAttribute("hotel", hotel);
        model.addAttribute("reviews", reviews);
        model.addAttribute("count", reviews.size());
        model.addAttribute("average", avg);
    }
}
