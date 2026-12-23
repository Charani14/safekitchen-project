package com.safekitchen.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

// Table 2: users (officer, manager, staff)
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    // Primary key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Full name
    @Column(nullable = false, length = 100)
    private String name;

    // Login email, unique
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    // BCrypt hashed password
    @Column(nullable = false, length = 100)
    private String password;

    // OFFICER, MANAGER or STAFF
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    // Many users belong to one hotel (null for officer)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "hotel_id")
    private Hotel hotel;

    // Duty start time
    @Column(name = "duty_start")
    private LocalTime dutyStart;

    // Duty end time
    @Column(name = "duty_end")
    private LocalTime dutyEnd;
}
