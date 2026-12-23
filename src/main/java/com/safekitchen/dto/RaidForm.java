package com.safekitchen.dto;

import com.safekitchen.model.HotelStatus;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

// Form for officer raid: remark, raid date, status
@Data
public class RaidForm {

    // Remark after checking the physical kitchen
    @NotBlank(message = "Enter raid remark")
    @Size(max = 500, message = "Remark must be under 500 characters")
    private String officerRemark;

    // Date of raid
    @NotNull(message = "Choose raid date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate lastRaidDate;

    // New hotel status
    @NotNull(message = "Choose status")
    private HotelStatus status;
}
