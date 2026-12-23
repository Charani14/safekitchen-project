package com.safekitchen.config;

import com.safekitchen.model.*;
import com.safekitchen.repository.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

// Adds sample data on startup. Safe to run every time: it only adds what is missing.
@Component
public class DataSeeder implements ApplicationRunner {

    private final HotelRepository hotels;
    private final UserRepository users;
    private final StockItemRepository stock;
    private final CleaningLogRepository cleaning;
    private final ReviewRepository reviews;
    private final PasswordEncoder encoder;

    // Spring gives us the repositories and password encoder
    public DataSeeder(HotelRepository hotels, UserRepository users, StockItemRepository stock,
                      CleaningLogRepository cleaning, ReviewRepository reviews, PasswordEncoder encoder) {
        this.hotels = hotels;
        this.users = users;
        this.stock = stock;
        this.cleaning = cleaning;
        this.reviews = reviews;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        // remove the old DISPOSE task option from rows saved before this change
        stock.clearLegacyDisposeTasks();
        // ----- hotels (found by license, created if missing) -----
        Hotel h1 = hotels.findByLicenseNo("FSSAI-MP-1001").orElseGet(() -> {
            Hotel h = new Hotel();
            h.setName("Hotel Sagar Veg Palace");
            h.setOwnerName("Ramesh Sharma");
            h.setAddress("MP Nagar, Bhopal");
            h.setLicenseNo("FSSAI-MP-1001");
            h.setStatus(HotelStatus.ACTIVE);
            h.setApprovalStatus(ApprovalStatus.APPROVED);
            h.setDescription("Pure vegetarian kitchen serving breakfast, lunch and dinner. Daily hygiene checks are recorded.");
            return hotels.save(h);
        });
        Hotel h2 = hotels.findByLicenseNo("FSSAI-MP-1002").orElseGet(() -> {
            Hotel h = new Hotel();
            h.setName("Royal Non-Veg Dhaba");
            h.setOwnerName("Imran Khan");
            h.setAddress("New Market, Bhopal");
            h.setLicenseNo("FSSAI-MP-1002");
            h.setStatus(HotelStatus.WARNING);
            h.setApprovalStatus(ApprovalStatus.APPROVED);
            h.setOfficerRemark("Fridge temperature was high during last raid");
            h.setLastRaidDate(LocalDate.of(2026, 12, 1));
            h.setDescription("Non-veg dhaba famous for tandoor dishes.");
            return hotels.save(h);
        });

        // hotels created before approval existed are approved automatically
        hotels.findAll().forEach(h -> {
            if (h.getApprovalStatus() == null) {
                h.setApprovalStatus(ApprovalStatus.APPROVED);
                hotels.save(h);
            }
        });

        // ----- users (found by email, created if missing) -----
        createUser("officer@safekitchen.gov.in", "Anita Verma (Officer)", "Officer@123", Role.OFFICER, null, null, null);
        User manager = createUser("manager@sagar.com", "Ramesh Sharma", "Manager@123", Role.MANAGER, h1,
                LocalTime.of(8, 0), LocalTime.of(16, 0));
        User suresh = createUser("staff@sagar.com", "Suresh Yadav", "Staff@123", Role.STAFF, h1,
                LocalTime.of(10, 0), LocalTime.of(18, 0));
        User pooja = createUser("pooja@sagar.com", "Pooja Patel", "Staff@123", Role.STAFF, h1,
                LocalTime.of(14, 0), LocalTime.of(22, 0));

        // ----- stock for hotel 1 (only if the hotel has no stock yet) -----
        if (stock.findByHotelIdOrderByExpiryDateAsc(h1.getId()).isEmpty()) {
            addStock(h1, suresh, "Paneer", FoodType.VEG, 12, "kg", 5, LocalDate.of(2026, 12, 16), LocalDate.of(2026, 12, 12));
            addStock(h1, suresh, "Tomato", FoodType.VEG, 3, "kg", 10, LocalDate.of(2026, 12, 25), LocalDate.of(2026, 12, 13));
            addStock(h1, suresh, "Milk", FoodType.VEG, 20, "litre", 10, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 10));
            addStock(h1, pooja, "Rice", FoodType.VEG, 50, "kg", 20, LocalDate.of(2027, 6, 30), LocalDate.of(2026, 12, 14));
            addStock(h1, pooja, "Chicken", FoodType.NONVEG, 8, "kg", 4, LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 14));
        }

        // ----- cleaning logs for hotel 1 -----
        if (cleaning.findByHotelIdOrderByLogDateDescIdDesc(h1.getId()).isEmpty()) {
            addLog(h1, suresh, LocalDate.of(2026, 12, 14), Area.KITCHEN, "Floor and counters cleaned", 24.5);
            addLog(h1, suresh, LocalDate.of(2026, 12, 14), Area.FRIDGE, "Fridge cleaned and checked", 4.0);
            addLog(h1, suresh, LocalDate.of(2026, 12, 13), Area.KITCHEN, "Full kitchen deep clean", 25.0);
        }

        // ----- customer reviews -----
        if (reviews.findByHotelIdOrderByCreatedAtDesc(h1.getId()).isEmpty()) {
            addReview(h1, "Ramesh Gupta", 5, "Food was fresh and the kitchen looked very clean.", LocalDateTime.of(2026, 12, 12, 13, 30));
            addReview(h1, "Neha Verma", 4, "Good service, a bit crowded at lunch time.", LocalDateTime.of(2026, 12, 13, 20, 10));
            addReview(h1, "Vikas Tiwari", 2, "Waited too long for food.", LocalDateTime.of(2026, 12, 14, 9, 5));
        }
        if (reviews.findByHotelIdOrderByCreatedAtDesc(h2.getId()).isEmpty()) {
            addReview(h2, "Rahul Jain", 1, "Bad smell near the kitchen area.", LocalDateTime.of(2026, 12, 5, 19, 45));
            addReview(h2, "Anjali Singh", 2, "Food quality has dropped recently.", LocalDateTime.of(2026, 12, 9, 21, 0));
        }
    }

    // Find user by email or create it with an encoded password
    private User createUser(String email, String name, String plainPassword, Role role,
                            Hotel hotel, LocalTime start, LocalTime end) {
        return users.findByEmail(email).orElseGet(() -> {
            User u = new User();
            u.setName(name);
            u.setEmail(email);
            u.setPassword(encoder.encode(plainPassword));
            u.setRole(role);
            u.setHotel(hotel);
            u.setDutyStart(start);
            u.setDutyEnd(end);
            return users.save(u);
        });
    }

    private void addStock(Hotel h, User by, String name, FoodType type, int qty, String unit,
                          int min, LocalDate expiry, LocalDate entry) {
        StockItem s = new StockItem();
        s.setHotel(h);
        s.setAddedBy(by);
        s.setName(name);
        s.setType(type);
        s.setQuantity(qty);
        s.setUnit(unit);
        s.setMinQuantity(min);
        s.setExpiryDate(expiry);
        s.setEntryDate(entry);
        stock.save(s);
    }

    private void addLog(Hotel h, User by, LocalDate day, Area area, String work, double temp) {
        CleaningLog c = new CleaningLog();
        c.setHotel(h);
        c.setUser(by);
        c.setLogDate(day);
        c.setArea(area);
        c.setWorkDone(work);
        c.setTemperature(temp);
        cleaning.save(c);
    }

    private void addReview(Hotel h, String name, int rating, String comment, LocalDateTime when) {
        Review r = new Review();
        r.setHotel(h);
        r.setCustomerName(name);
        r.setRating(rating);
        r.setComment(comment);
        r.setCreatedAt(when);
        reviews.save(r);
    }
}
