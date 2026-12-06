package com.elcacique.parking.util;

import com.elcacique.parking.exception.InvalidEnergyException;
import com.elcacique.parking.model.Tariff;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class EnergyParser {

    private EnergyParser() {
    }


    public static BigDecimal parse(String text) throws InvalidEnergyException {
        if (text == null || text.isBlank()) {
            return Tariff.ZERO_KWH;
        }
        String clean = text.strip();
        if (!clean.matches("\\d+([.,]\\d)?")) {
            throw new InvalidEnergyException(
                    "Los kWh deben ser un número positivo con un decimal como máximo (use punto o coma).");
        }
        BigDecimal value = new BigDecimal(clean.replace(',', '.')).setScale(1, RoundingMode.UNNECESSARY);
        if (value.compareTo(Tariff.MAX_KWH) > 0) {
            throw new InvalidEnergyException("Nadie puede cargar más de " + Tariff.MAX_KWH + " kWh.");
        }
        return value;
    }
}
