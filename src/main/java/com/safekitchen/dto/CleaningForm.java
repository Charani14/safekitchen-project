package com.safekitchen.dto;

import com.safekitchen.model.Area;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

// Form for a cleaning and temperature entry (Staff)
@Data
public class CleaningForm {

    // Date of cleaning
    @NotNull(message = "Choose date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate logDate;

    // Area cleaned
    @NotNull(message = "Choose area")
    private Area area;

    // What was done
    @NotBlank(message = "Enter work done")
    @Size(max = 255)
    private String workDone;

    // Temperature in Celsius
    @NotNull(message = "Enter temperature")
    @Min(value = -50, message = "Temperature cannot be below -50")
    @Max(value = 100, message = "Temperature cannot be above 100")
    private Double temperature;
}
