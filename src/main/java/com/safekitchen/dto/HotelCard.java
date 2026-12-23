package com.safekitchen.dto;

import com.safekitchen.model.Hotel;
import lombok.AllArgsConstructor;
import lombok.Getter;

// One hotel card on the home page: hotel + average rating + review count
@Getter
@AllArgsConstructor
public class HotelCard {

    private final Hotel hotel;
    private final double average;
    private final int count;
}
