package com.elcacique.parking.model;

import java.math.BigDecimal;


public record BillDetail(long minutes, int fractions, int nightFractions, long parkingValue, long discount,
                         BigDecimal kwh, long energyValue, long subtotal, long total) {
}
