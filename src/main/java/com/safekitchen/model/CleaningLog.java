package com.safekitchen.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

// Table 4: cleaning_logs
// Rule: only one log per hotel, per area, per day (unique constraint below)
@Entity
@Table(name = "cleaning_logs",
       uniqueConstraints = @UniqueConstraint(columnNames = {"hotel_id", "area", "log_date"}))
@Getter
@Setter
@NoArgsConstructor
public class CleaningLog {

    // Primary key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Hotel of this log
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "hotel_id", nullable = false)
    private Hotel hotel;

    // User who did the cleaning
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Date of cleaning
    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;

    // Area: KITCHEN, VEG_STORE, etc.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Area area;

    // What was done
    @Column(name = "work_done", nullable = false, length = 255)
    private String workDone;

    // Temperature in Celsius
    @Column(nullable = false)
    private Double temperature;
}
