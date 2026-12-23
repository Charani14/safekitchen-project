package com.safekitchen.service;

import com.safekitchen.dto.RegisterForm;
import com.safekitchen.model.ApprovalStatus;
import com.safekitchen.model.Hotel;
import com.safekitchen.model.HotelStatus;
import com.safekitchen.model.Role;
import com.safekitchen.model.User;
import com.safekitchen.repository.HotelRepository;
import com.safekitchen.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

// Business logic for users: sign up, staff list, duty timing
@Service
public class UserService {

    private final UserRepository userRepository;
    private final HotelRepository hotelRepository;
    private final PasswordEncoder passwordEncoder;

    // Spring gives us the repositories and encoder
    public UserService(UserRepository userRepository,
                       HotelRepository hotelRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.hotelRepository = hotelRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Sign up:
    // MANAGER registers a NEW hotel and becomes its manager
    // STAFF joins an EXISTING hotel using its license number
    @Transactional
    public void register(RegisterForm form) {
        // officer role cannot be created here
        if (form.getRole() == Role.OFFICER) {
            throw new BusinessException("Officer cannot sign up; create officer through SQL script");
        }
        // email must be unique
        String email = form.getEmail().trim();
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException("This email is already registered");
        }
        String license = form.getLicenseNo().trim();
        Hotel hotel;

        if (form.getRole() == Role.MANAGER) {
            // manager must give hotel details
            if (isBlank(form.getHotelName()) || isBlank(form.getOwnerName()) || isBlank(form.getAddress())) {
                throw new BusinessException("Hotel name, owner name and address are required for manager sign up");
            }
            // license must not be used by another hotel
            if (hotelRepository.existsByLicenseNoIgnoreCase(license)) {
                throw new BusinessException("This license number is already registered. Ask the hotel manager to add you as staff.");
            }
            // create the new hotel
            hotel = new Hotel();
            hotel.setName(form.getHotelName().trim());
            hotel.setOwnerName(form.getOwnerName().trim());
            hotel.setAddress(form.getAddress().trim());
            hotel.setLicenseNo(license);
            hotel.setStatus(HotelStatus.ACTIVE);
            hotel.setApprovalStatus(ApprovalStatus.PENDING);
            hotel.setDescription(null);
            hotel = hotelRepository.save(hotel);
        } else {
            // staff: hotel must already exist
            hotel = hotelRepository.findByLicenseNoIgnoreCase(license)
                    .orElseThrow(() -> new BusinessException("No hotel found with this license number. Ask your manager for the correct number."));
            // hotel must be approved by officer first
            if (hotel.getApprovalStatus() != ApprovalStatus.APPROVED) {
                throw new BusinessException("This hotel is waiting for officer approval, or was not approved");
            }
            // closed hotel cannot get new users
            if (hotel.getStatus() == HotelStatus.CLOSED) {
                throw new BusinessException("This hotel is CLOSED, sign up not allowed");
            }
        }

        // build user
        User user = new User();
        user.setName(form.getName().trim());
        user.setEmail(email);
        // hash password with BCrypt before saving
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRole(form.getRole());
        user.setHotel(hotel);
        userRepository.save(user);
    }

    // True if text is null or only spaces
    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    // Find user by email (used after login)
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("User not found"));
    }

    // Find user by id (used by duty form)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("User not found"));
    }

    // All staff of a hotel
    public List<User> staffOfHotel(Long hotelId) {
        return userRepository.findByHotelIdAndRole(hotelId, Role.STAFF);
    }

    // Manager sets duty timing of a staff of own hotel
    @Transactional
    public void updateDuty(Long staffId, Hotel managerHotel, LocalTime start, LocalTime end) {
        // staff must exist
        User staff = userRepository.findById(staffId)
                .orElseThrow(() -> new BusinessException("Staff not found"));
        // staff must be of same hotel and role STAFF
        if (staff.getHotel() == null || !staff.getHotel().getId().equals(managerHotel.getId())
                || staff.getRole() != Role.STAFF) {
            throw new BusinessException("This staff does not belong to your hotel");
        }
        // end must be after start
        if (!end.isAfter(start)) {
            throw new BusinessException("Duty end must be after duty start");
        }
        // save new timing
        staff.setDutyStart(start);
        staff.setDutyEnd(end);
        userRepository.save(staff);
    }
}
