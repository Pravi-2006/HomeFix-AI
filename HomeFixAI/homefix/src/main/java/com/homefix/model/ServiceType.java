package com.homefix.model;

public enum ServiceType {
    PLUMBER("Plumbing", 300.0, 800.0),
    ELECTRICIAN("Electrical Work", 250.0, 700.0),
    CARPENTER("Carpentry", 200.0, 600.0),
    PAINTER("Painting", 150.0, 500.0),
    CLEANER("Cleaning", 100.0, 400.0),
    AC_TECHNICIAN("AC Repair", 350.0, 900.0);

    private final String displayName;
    private final double basePrice;
    private final double maxPrice;

    ServiceType(String displayName, double basePrice, double maxPrice) {
        this.displayName = displayName;
        this.basePrice = basePrice;
        this.maxPrice = maxPrice;
    }

    public String getDisplayName() { return displayName; }
    public double getBasePrice() { return basePrice; }
    public double getMaxPrice() { return maxPrice; }
}
