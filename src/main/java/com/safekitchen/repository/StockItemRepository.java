package com.safekitchen.repository;

import com.safekitchen.model.StockItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// Database queries for stock items
public interface StockItemRepository extends JpaRepository<StockItem, Long> {

    // All stock of one hotel, nearest expiry first
    List<StockItem> findByHotelIdOrderByExpiryDateAsc(Long hotelId);

    // Stock added by one user (for My Records)
    List<StockItem> findByAddedByIdOrderByIdDesc(Long userId);

    // Search stock by name inside one hotel
    @Query("select s from StockItem s where s.hotel.id = :hid "
         + "and lower(s.name) like lower(concat('%', :q, '%')) order by s.expiryDate")
    List<StockItem> search(@Param("hid") Long hotelId, @Param("q") String q);

    // Open tasks assigned to one staff member (not marked done yet)
    @Query("select s from StockItem s where s.assignedTo.id = :uid "
         + "and (s.taskDone is null or s.taskDone = false) order by s.taskDate desc")
    List<StockItem> openTasksFor(@Param("uid") Long userId);

    // Delete stock of this hotel, plus items added or assigned to its users
    @Modifying
    @Query(value = "delete from stock_items where hotel_id = :hid "
                 + "or added_by in (select id from users where hotel_id = :hid) "
                 + "or assigned_to in (select id from users where hotel_id = :hid)",
           nativeQuery = true)
    int deleteForHotel(@Param("hid") Long hotelId);

    // Old rows may still have task_action = DISPOSE (option removed); clear them
    @Modifying
    @Query(value = "update stock_items set task_action = null where task_action = 'DISPOSE'", nativeQuery = true)
    int clearLegacyDisposeTasks();
}
