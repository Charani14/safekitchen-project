package com.safekitchen.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalTime;

// Form for manager to set staff duty timing
@Data
public class DutyForm {

    // Duty start time (HH:mm)
    @NotNull(message = "Choose duty start time")
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime dutyStart;

    // Duty end time (HH:mm)
    @NotNull(message = "Choose duty end time")
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime dutyEnd;
}
