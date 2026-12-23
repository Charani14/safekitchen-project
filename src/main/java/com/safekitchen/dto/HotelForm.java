package com.safekitchen.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

// Form for adding / editing a hotel (Officer)
@Data
public class HotelForm {

    // Hotel name
    @NotBlank(message = "Hotel name is required")
    @Size(max = 120, message = "Name must be under 120 characters")
    private String name;

    // Owner name
    @NotBlank(message = "Owner name is required")
    @Size(max = 100)
    private String ownerName;

    // Address
    @NotBlank(message = "Address is required")
    @Size(max = 255)
    private String address;

    // License number
    @NotBlank(message = "License number is required")
    @Size(max = 50)
    private String licenseNo;
}
