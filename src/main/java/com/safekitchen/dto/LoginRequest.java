package com.safekitchen.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

// JSON body for REST login (Postman)
@Data
public class LoginRequest {

    // Email
    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email")
    private String email;

    // Password
    @NotBlank(message = "Password is required")
    private String password;
}
