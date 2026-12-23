package com.safekitchen.dto;

import com.safekitchen.model.Role;
import jakarta.validation.constraints.*;
import lombok.Data;

// Form for sign up.
// MANAGER registers a NEW hotel (hotel fields required).
// STAFF joins an EXISTING hotel (only license number is needed).
@Data
public class RegisterForm {

    // Full name of the person
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be under 100 characters")
    private String name;

    // Login email
    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email")
    private String email;

    // Password (BCrypt will hash it)
    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 50, message = "Password must be 6 to 50 characters")
    private String password;

    // MANAGER or STAFF
    @NotNull(message = "Choose a role")
    private Role role;

    // FSSAI / license number (new hotel for manager, existing hotel for staff)
    @NotBlank(message = "License number is required")
    @Size(max = 50, message = "License number must be under 50 characters")
    private String licenseNo;

    // Manager only: name of the hotel being registered
    @Size(max = 120, message = "Hotel name must be under 120 characters")
    private String hotelName;

    // Manager only: owner of the hotel
    @Size(max = 100, message = "Owner name must be under 100 characters")
    private String ownerName;

    // Manager only: address of the hotel
    @Size(max = 255, message = "Address must be under 255 characters")
    private String address;
}
