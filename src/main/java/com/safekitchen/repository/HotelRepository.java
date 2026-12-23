package com.safekitchen.repository;

import com.safekitchen.model.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

// Database queries for hotels
public interface HotelRepository extends JpaRepository<Hotel, Long> {

    // Find hotel by license number (used at sign up)
    Optional<Hotel> findByLicenseNo(String licenseNo);

    // Find hotel by license ignoring capital/small letters (used at sign up)
    Optional<Hotel> findByLicenseNoIgnoreCase(String licenseNo);

    // Check if license already exists (ignoring capital/small letters)
    boolean existsByLicenseNoIgnoreCase(String licenseNo);

    // Check if license already exists
    boolean existsByLicenseNo(String licenseNo);

    // Search hotel by name or license (case-insensitive)
    @Query("select h from Hotel h where lower(h.name) like lower(concat('%', :q, '%')) "
         + "or lower(h.licenseNo) like lower(concat('%', :q, '%'))")
    List<Hotel> search(@Param("q") String q);
}
