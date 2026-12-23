package com.safekitchen.repository;

import com.safekitchen.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// Database queries for reviews
public interface ReviewRepository extends JpaRepository<Review, Long> {

    // All reviews of one hotel, newest first
    List<Review> findByHotelIdOrderByCreatedAtDesc(Long hotelId);

    // Delete all reviews of one hotel
    @Modifying
    @Query("delete from Review r where r.hotel.id = :hid")
    int deleteForHotel(@Param("hid") Long hotelId);
}
