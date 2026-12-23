package com.safekitchen.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

// Table 3: stock_items (many stock items belong to one hotel)
@Entity
@Table(name = "stock_items")
@Getter
@Setter
@NoArgsConstructor
public class StockItem {

    // Primary key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Hotel that owns this stock
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "hotel_id", nullable = false)
    private Hotel hotel;

    // Staff/manager who added this item
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "added_by", nullable = false)
    private User addedBy;

    // Item name like Paneer, Chicken
    @Column(nullable = false, length = 120)
    private String name;

    // VEG or NONVEG
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private FoodType type;

    // Current quantity (never negative)
    @Column(nullable = false)
    private Integer quantity;

    // Unit like kg, litre
    @Column(nullable = false, length = 20)
    private String unit;

    // Kept in database for older rows; not shown in the app any more
    @Column(name = "min_quantity", nullable = false)
    private Integer minQuantity = 0;

    // Expiry date
    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;



    // Date when item was entered (daily tracking)
    @Column(name = "entry_date")
    private LocalDate entryDate;

    // Task assigned by manager for this item (null = no task)
    @Enumerated(EnumType.STRING)
    @Column(name = "task_action", length = 30)
    private TaskAction taskAction;

    // Staff member the task is assigned to (null = not assigned)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assigned_to")
    private User assignedTo;

    // Date the task was assigned
    @Column(name = "task_date")
    private LocalDate taskDate;

    // True when staff marked the task done (null counts as not done)
    @Column(name = "task_done")
    private Boolean taskDone;

    // True if expiry date is before today
    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    // True if expiry is within next 3 days (today included) and not yet expired
    public boolean isExpiringSoon() {
        LocalDate today = LocalDate.now();
        return !isExpired() && expiryDate != null && !expiryDate.isAfter(today.plusDays(3));
    }
}
