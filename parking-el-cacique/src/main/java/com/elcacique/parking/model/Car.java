package com.elcacique.parking.model;

public class Car extends Vehicle {

    public static final long RATE_PER_FRACTION = 1_200;
    public static final long DAILY_CAP = 25_000;

    public Car(String plate, boolean electric) {
        super(plate, electric);
    }

    @Override
    public VehicleType getType() {
        return VehicleType.CAR;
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
