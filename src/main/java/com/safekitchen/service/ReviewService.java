package com.safekitchen.service;

import com.safekitchen.dto.HotelCard;
import com.safekitchen.dto.ReviewForm;
import com.safekitchen.model.Hotel;
import com.safekitchen.model.Review;
import com.safekitchen.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Business logic for customer reviews and hotel cards
@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final HotelService hotelService;

    // Spring gives us the repository and hotel service
    public ReviewService(ReviewRepository reviewRepository, HotelService hotelService) {
        this.reviewRepository = reviewRepository;
        this.hotelService = hotelService;
    }

    // Save a review posted by a customer
    @Transactional
    public void add(Long hotelId, ReviewForm form) {
        // hotel must exist
        Hotel hotel = hotelService.find(hotelId);
        Review r = new Review();
        r.setHotel(hotel);
        r.setCustomerName(form.getCustomerName().trim());
        r.setRating(form.getRating());
        r.setComment(form.getComment().trim());
        r.setCreatedAt(LocalDateTime.now());
        reviewRepository.save(r);
    }

    // All reviews of a hotel, newest first
    public List<Review> listForHotel(Long hotelId) {
        return reviewRepository.findByHotelIdOrderByCreatedAtDesc(hotelId);
    }

    // Hotel cards for home page (search by name or license is optional)
    public List<HotelCard> cards(String q) {
        List<HotelCard> out = new ArrayList<>();
        for (Hotel h : hotelService.list(q)) {
            // only approved hotels are public
            if (h.getApprovalStatus() != com.safekitchen.model.ApprovalStatus.APPROVED) continue;
            List<Review> rs = listForHotel(h.getId());
            // average of all stars; 0 if no reviews yet
            double avg = rs.stream().mapToInt(Review::getRating).average().orElse(0.0);
            out.add(new HotelCard(h, avg, rs.size()));
        }
        return out;
    }
}
