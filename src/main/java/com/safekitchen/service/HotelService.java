package com.safekitchen.service;

import com.safekitchen.dto.HotelForm;
import com.safekitchen.dto.RaidForm;
import com.safekitchen.model.ApprovalStatus;
import com.safekitchen.model.Hotel;
import com.safekitchen.repository.CleaningLogRepository;
import com.safekitchen.repository.HotelRepository;
import com.safekitchen.repository.ReviewRepository;
import com.safekitchen.repository.StockItemRepository;
import com.safekitchen.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Business logic for hotels (officer side)
@Service
public class HotelService {

    private final HotelRepository hotelRepository;
    private final UserRepository userRepository;
    private final StockItemRepository stockRepository;
    private final CleaningLogRepository cleaningRepository;
    private final ReviewRepository reviewRepository;

    // Spring gives us the repositories
    public HotelService(HotelRepository hotelRepository,
                        UserRepository userRepository,
                        StockItemRepository stockRepository,
                        CleaningLogRepository cleaningRepository,
                        ReviewRepository reviewRepository) {
        this.hotelRepository = hotelRepository;
        this.userRepository = userRepository;
        this.stockRepository = stockRepository;
        this.cleaningRepository = cleaningRepository;
        this.reviewRepository = reviewRepository;
    }

    // List all hotels, or search by name/license if q is given
    public List<Hotel> list(String q) {
        // empty search = all hotels
        if (q == null || q.isBlank()) {
            return hotelRepository.findAll();
        }
        return hotelRepository.search(q.trim());
    }

    // Get one hotel or throw error
    public Hotel find(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Hotel not found"));
    }

    // Add new hotel
    @Transactional
    public Hotel create(HotelForm form) {
        // license must be unique
        if (hotelRepository.existsByLicenseNo(form.getLicenseNo())) {
            throw new BusinessException("This license number already exists");
        }
        Hotel h = new Hotel();
        copy(form, h);
        return hotelRepository.save(h);
    }

    // Edit existing hotel
    @Transactional
    public void update(Long id, HotelForm form) {
        Hotel h = find(id);
        // license must be unique (except this hotel)
        hotelRepository.findByLicenseNo(form.getLicenseNo()).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new BusinessException("This license number belongs to another hotel");
            }
        });
        copy(form, h);
        hotelRepository.save(h);
    }

    // Delete hotel with all its data. Bulk SQL deletes run in a safe order:
    // reviews, stock, cleaning logs (rows that point to users), then users, then the hotel.
    @Transactional
    public void delete(Long id) {
        Hotel h = find(id);
        reviewRepository.deleteForHotel(id);
        stockRepository.deleteForHotel(id);
        cleaningRepository.deleteForHotel(id);
        userRepository.deleteForHotel(id);
        hotelRepository.delete(h);
    }

    // Officer raid: save remark, raid date and new status
    @Transactional
    public void raid(Long id, RaidForm form) {
        Hotel h = find(id);
        h.setOfficerRemark(form.getOfficerRemark());
        h.setLastRaidDate(form.getLastRaidDate());
        h.setStatus(form.getStatus());
        hotelRepository.save(h);
    }

    // Manager updates description and (optionally) photo of own hotel
    @Transactional
    public void updateProfile(Long id, String description, String imagePath) {
        Hotel h = find(id);
        h.setDescription(description);
        // keep old photo if no new file was uploaded
        if (imagePath != null) {
            h.setImagePath(imagePath);
        }
        hotelRepository.save(h);
    }

    // Officer approves a hotel registered by a manager
    @Transactional
    public void approveHotel(Long id) {
        Hotel h = find(id);
        h.setApprovalStatus(ApprovalStatus.APPROVED);
        hotelRepository.save(h);
    }

    // Officer rejects a hotel registration
    @Transactional
    public void rejectHotel(Long id) {
        Hotel h = find(id);
        h.setApprovalStatus(ApprovalStatus.REJECTED);
        hotelRepository.save(h);
    }

    // Build form from hotel (used in edit page)
    public HotelForm toForm(Hotel h) {
        HotelForm f = new HotelForm();
        f.setName(h.getName());
        f.setOwnerName(h.getOwnerName());
        f.setAddress(h.getAddress());
        f.setLicenseNo(h.getLicenseNo());
        return f;
    }

    // Copy form values into entity
    private void copy(HotelForm form, Hotel h) {
        h.setName(form.getName());
        h.setOwnerName(form.getOwnerName());
        h.setAddress(form.getAddress());
        h.setLicenseNo(form.getLicenseNo().trim());
    }
}
