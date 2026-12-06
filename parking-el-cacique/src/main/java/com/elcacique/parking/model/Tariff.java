package com.elcacique.parking.model;

import java.math.BigDecimal;
import java.math.RoundingMode;


public final class Tariff {

    public static final int FREE_MINUTES = 10;
    public static final int FRACTION_MINUTES = 15;
    public static final int MINUTES_PER_DAY = 24 * 60;
    public static final int NIGHT_START_HOUR = 22;
    public static final int NIGHT_END_HOUR = 6;
    public static final int NIGHT_SURCHARGE_PERCENT = 20;
    public static final int ELECTRIC_DISCOUNT_PERCENT = 50;
    public static final long ENERGY_PRICE_PER_KWH = 900;
    public static final long ROUNDING_STEP = 50;
    public static final BigDecimal MAX_KWH = new BigDecimal("80");
    public static final BigDecimal ZERO_KWH = new BigDecimal("0.0");

    private Tariff() {
    }

    public static long energyValue(BigDecimal kwh) {
        return kwh.multiply(BigDecimal.valueOf(ENERGY_PRICE_PER_KWH))
                .setScale(0, RoundingMode.HALF_UP).longValueExact();
    }


    public static long roundUp(long amount) {
        return (amount + ROUNDING_STEP - 1) / ROUNDING_STEP * ROUNDING_STEP;
    }
}
