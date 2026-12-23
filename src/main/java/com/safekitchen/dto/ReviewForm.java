package com.safekitchen.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

// Form filled by a customer on the public hotel page
@Data
public class ReviewForm {

    // Customer name (no login, so we just ask for a name)
    @NotBlank(message = "Please enter your name")
    @Size(max = 60, message = "Name must be under 60 characters")
    private String customerName;

    // Star rating 1 to 5
    @NotNull(message = "Please choose a star rating")
    @Min(value = 1, message = "Rating must be between 1 and 5")
    @Max(value = 5, message = "Rating must be between 1 and 5")
    private Integer rating;

    // Comment about the hotel
    @NotBlank(message = "Please write a short comment")
    @Size(max = 500, message = "Comment must be under 500 characters")
    private String comment;
}
