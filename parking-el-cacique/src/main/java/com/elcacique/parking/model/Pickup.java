package com.elcacique.parking.model;

import com.elcacique.parking.exception.InvalidVehicleException;


public class Pickup extends Car {

    public static final long DAILY_CAP = 30_000;

    public Pickup(String plate, boolean electric) throws InvalidVehicleException {
        super(plate, electric);
        if (electric) {
            throw new InvalidVehicleException("El convenio eléctrico no aplica a camionetas.");
        }
    }

    @Override
    public VehicleType getType() {
        return VehicleType.PICKUP;
    }

    @Override
    public long getRatePerFraction() {
        return super.getRatePerFraction() * 125 / 100;
    }

    @Override
    public long getDailyCap() {
        return DAILY_CAP;
    }
}
