package com.elcacique.parking.model;

import java.util.regex.Pattern;

public enum VehicleType {
    CAR("CARRO", "Carro", ParkingZone.CAR_ZONE, "[A-Z]{3}[0-9]{3}",
            "tres letras y tres números (ej. ABC123)", true),
    PICKUP("CAMIONETA", "Camioneta", ParkingZone.CAR_ZONE, "[A-Z]{3}[0-9]{3}",
            "tres letras y tres números (ej. ABC123)", false),
    MOTORCYCLE("MOTO", "Moto", ParkingZone.MOTORCYCLE_ZONE, "[A-Z]{3}[0-9]{2}[A-Z]",
            "tres letras, dos números y una letra al final (ej. ABC12D)", true);

    private final String fileName;
    private final String displayName;
    private final ParkingZone zone;
    private final Pattern platePattern;
    private final String plateHint;
    private final boolean electricAllowed;

    VehicleType(String fileName, String displayName, ParkingZone zone, String platePattern,
                String plateHint, boolean electricAllowed) {
        this.fileName = fileName;
        this.displayName = displayName;
        this.zone = zone;
        this.platePattern = Pattern.compile(platePattern);
        this.plateHint = plateHint;
        this.electricAllowed = electricAllowed;
    }

    public String getFileName() {
        return fileName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public ParkingZone getZone() {
        return zone;
    }

    public String getPlateHint() {
        return plateHint;
    }

    public boolean allowsElectric() {
        return electricAllowed;
    }

    public boolean isValidPlate(String normalizedPlate) {
        return platePattern.matcher(normalizedPlate).matches();
    }

    public static VehicleType fromFileName(String name) {
        for (VehicleType type : values()) {
            if (type.fileName.equals(name)) {
                return type;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
