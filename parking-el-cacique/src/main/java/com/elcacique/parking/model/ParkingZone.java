package com.elcacique.parking.model;

public enum ParkingZone {
    CAR_ZONE(40, "carros"),
    MOTORCYCLE_ZONE(25, "motos");

    private final int capacity;
    private final String label;

    ParkingZone(int capacity, String label) {
        this.capacity = capacity;
        this.label = label;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getLabel() {
        return label;
    }
}
