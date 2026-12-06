package com.elcacique.parking.model;

import com.elcacique.parking.exception.InvalidPlateException;
import com.elcacique.parking.exception.InvalidVehicleException;
import com.elcacique.parking.util.PlateUtil;

public final class VehicleFactory {

    private VehicleFactory() {
    }

    public static Vehicle create(VehicleType type, String rawPlate, boolean electric)
            throws InvalidPlateException, InvalidVehicleException {
        if (type == null) {
            throw new InvalidVehicleException("Seleccione el tipo de vehículo.");
        }
        String plate = PlateUtil.normalize(rawPlate);
        if (plate.isEmpty()) {
            throw new InvalidPlateException("Escriba la placa del vehículo.");
        }
        if (!type.isValidPlate(plate)) {
            throw new InvalidPlateException("La placa «" + plate + "» no es válida para "
                    + type.getDisplayName().toLowerCase() + ": debe tener " + type.getPlateHint() + ".");
        }
        if (electric && !type.allowsElectric()) {
            throw new InvalidVehicleException("El convenio eléctrico no aplica a camionetas.");
        }
        return switch (type) {
            case CAR -> new Car(plate, electric);
            case PICKUP -> new Pickup(plate, electric);
            case MOTORCYCLE -> new Motorcycle(plate, electric);
        };
    }
}
