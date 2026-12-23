package com.safekitchen.model;

// Approval state of a hotel registered by a manager
public enum ApprovalStatus {
    PENDING,    // waiting for officer decision
    APPROVED,   // visible to public, staff can join
    REJECTED    // officer did not approve
}
