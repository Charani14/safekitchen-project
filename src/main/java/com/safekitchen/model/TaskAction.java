package com.safekitchen.model;

// Task the manager can assign for one stock item
public enum TaskAction {
    USE_FIRST("Use first (near expiry)"),
    REORDER("Reorder stock"),
    CHECK_QUALITY("Check quality and temperature");

    // Text shown in the UI
    private final String label;

    TaskAction(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
