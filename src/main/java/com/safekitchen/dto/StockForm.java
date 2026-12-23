package com.safekitchen.dto;

import com.safekitchen.model.FoodType;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

// Form for adding / editing stock (Staff)
@Data
public class StockForm {

    // Item name
    @NotBlank(message = "Item name is required")
    @Size(max = 120, message = "Name must be under 120 characters")
    private String name;

    // VEG or NONVEG
    @NotNull(message = "Choose VEG or NONVEG")
    private FoodType type;

    // Quantity (cannot be negative)
    @NotNull(message = "Enter quantity")
    @Min(value = 0, message = "Quantity cannot be negative")
    private Integer quantity;

    // Unit: only these values are allowed (dropdown in the form)
    @NotBlank(message = "Choose a unit")
    @Pattern(regexp = "kg|g|litre|ml|pcs|packet|dozen", message = "Choose a unit from the list")
    private String unit;

    // Expiry date
    @NotNull(message = "Choose expiry date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate expiryDate;
}
