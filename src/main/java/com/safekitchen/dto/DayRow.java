package com.safekitchen.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

// One row of daily tracking table (one day of hotel activity)
@Getter
@AllArgsConstructor
public class DayRow {

    private final LocalDate date;
    private final int cleaningCount;
    private final Double avgTemp;     // null if no cleaning/temperature entry that day
    private final int stockAdded;
}
