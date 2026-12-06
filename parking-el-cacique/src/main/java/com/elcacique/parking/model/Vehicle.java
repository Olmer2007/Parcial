package com.elcacique.parking.model;

public abstract class Vehicle implements Billable {

    private final String plate;
    private final boolean electric;

    protected Vehicle(String plate, boolean electric) {
        this.plate = plate;
        this.electric = electric;
    }

    public abstract VehicleType getType();

    public String getPlate() {
        return plate;
    }

    public boolean isElectric() {
        return electric;
    }

    public ParkingZone getZone() {
        return getType().getZone();
    }
}
