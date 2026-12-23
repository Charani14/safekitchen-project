package com.safekitchen.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

// Form for manager: hotel photo and description
@Data
public class HotelProfileForm {

    // Short description shown to customers
    @Size(max = 500, message = "Description must be under 500 characters")
    private String description;

    // Uploaded photo (optional)
    private MultipartFile image;
}
