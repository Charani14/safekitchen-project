package com.safekitchen.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

// Table 5: reviews given by customers (no login needed)
@Entity
@Table(name = "reviews")
@Getter
@Setter
@NoArgsConstructor
public class Review {

    // Primary key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Hotel that was reviewed (many reviews per hotel)
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "hotel_id", nullable = false)
    private Hotel hotel;

    // Name typed by customer
    @Column(name = "customer_name", nullable = false, length = 60)
    private String customerName;

    // Stars 1 to 5
    @Column(nullable = false)
    private Integer rating;

    // Comment text
    @Column(nullable = false, length = 500)
    private String comment;

    // When review was posted
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
