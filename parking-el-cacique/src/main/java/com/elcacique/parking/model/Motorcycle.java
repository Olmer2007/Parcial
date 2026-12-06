package com.elcacique.parking.model;

public class Motorcycle extends Vehicle {

    public static final long RATE_PER_FRACTION = 600;
    public static final long DAILY_CAP = 10_000;

    public Motorcycle(String plate, boolean electric) {
        super(plate, electric);
    }

    @Override
    public VehicleType getType() {
        return VehicleType.MOTORCYCLE;
    }

    @Override
    public long getRatePerFraction() {
        return RATE_PER_FRACTION;
    }

    @Override
    public long getDailyCap() {
        return DAILY_CAP;
    }
}
