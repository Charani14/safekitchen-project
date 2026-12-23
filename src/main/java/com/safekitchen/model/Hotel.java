package com.safekitchen.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

// Table 1: hotels
@Entity
@Table(name = "hotels")
@Getter
@Setter
@NoArgsConstructor
public class Hotel {

    // Primary key, auto increment
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Hotel name
    @Column(nullable = false, length = 120)
    private String name;

    // Owner name
    @Column(name = "owner_name", nullable = false, length = 100)
    private String ownerName;

    // Address
    @Column(nullable = false, length = 255)
    private String address;

    // License number, must be unique
    @Column(name = "license_no", nullable = false, unique = true, length = 50)
    private String licenseNo;

    // ACTIVE, WARNING or CLOSED
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private HotelStatus status = HotelStatus.ACTIVE;

    // Remark written by officer after raid
    @Column(name = "officer_remark", length = 500)
    private String officerRemark;

    // Date of last raid
    @Column(name = "last_raid_date")
    private LocalDate lastRaidDate;

    // Short description shown on the public page
    @Column(length = 500)
    private String description;

    // Uploaded photo path, e.g. /uploads/hotels/xxx.jpg (null = placeholder image)
    @Column(name = "image_path", length = 255)
    private String imagePath;

    // PENDING / APPROVED / REJECTED (hotels registered by managers need approval)
    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status", length = 20)
    private ApprovalStatus approvalStatus;
}
