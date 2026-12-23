package com.safekitchen.repository;

import com.safekitchen.model.Area;
import com.safekitchen.model.CleaningLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

// Database queries for cleaning logs
public interface CleaningLogRepository extends JpaRepository<CleaningLog, Long> {

    // All logs of one hotel, newest first
    List<CleaningLog> findByHotelIdOrderByLogDateDescIdDesc(Long hotelId);

    // Logs of one user (My Records)
    List<CleaningLog> findByUserIdOrderByIdDesc(Long userId);

    // Logs of one hotel on one day (for daily tracking)
    List<CleaningLog> findByHotelIdAndLogDate(Long hotelId, LocalDate logDate);

    // Check duplicate: same hotel, area and day
    boolean existsByHotelIdAndAreaAndLogDate(Long hotelId, Area area, LocalDate logDate);

    // Delete every log of this hotel and every log written by its users (needed before deleting users)
    @Modifying
    @Query(value = "delete from cleaning_logs where hotel_id = :hid or user_id in (select id from users where hotel_id = :hid)",
           nativeQuery = true)
    int deleteForHotel(@Param("hid") Long hotelId);
}
