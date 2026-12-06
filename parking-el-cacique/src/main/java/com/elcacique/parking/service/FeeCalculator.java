package com.elcacique.parking.service;

import com.elcacique.parking.model.BillDetail;
import com.elcacique.parking.model.Tariff;
import com.elcacique.parking.model.Vehicle;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

public class FeeCalculator {

    public BillDetail calculate(Vehicle vehicle, LocalDateTime entry, LocalDateTime exit, BigDecimal kwh) {
        long minutes = Duration.between(entry, exit).toMinutes();
        int fractions = 0;
        int nightFractions = 0;
        long parking = 0;


        if (minutes > Tariff.FREE_MINUTES) {
            fractions = (int) Math.ceilDiv(minutes, (long) Tariff.FRACTION_MINUTES);
            long rate = vehicle.getRatePerFraction();
            long nightRate = rate * (100 + Tariff.NIGHT_SURCHARGE_PERCENT) / 100;
            long cap = vehicle.getDailyCap();
            int fractionsPerDay = Tariff.MINUTES_PER_DAY / Tariff.FRACTION_MINUTES;

            long blockSum = 0;
            int currentBlock = 0;
            for (int i = 0; i < fractions; i++) {
                int block = i / fractionsPerDay;
                if (block != currentBlock) {
                    parking += Math.min(blockSum, cap);
                    blockSum = 0;
                    currentBlock = block;
                }
                LocalDateTime start = entry.plusMinutes((long) i * Tariff.FRACTION_MINUTES);
                if (isNight(start)) {
                    nightFractions++;
                    blockSum += nightRate;
                } else {
                    blockSum += rate;
                }
            }
            parking += Math.min(blockSum, cap);
        }

        long discount = vehicle.isElectric() ? parking * Tariff.ELECTRIC_DISCOUNT_PERCENT / 100 : 0;
        BigDecimal usedKwh = vehicle.isElectric() ? kwh : Tariff.ZERO_KWH;
        long energy = Tariff.energyValue(usedKwh);
        long subtotal = parking - discount + energy;
        long total = Tariff.roundUp(subtotal);
        return new BillDetail(minutes, fractions, nightFractions, parking, discount, usedKwh, energy, subtotal, total);
    }

    private boolean isNight(LocalDateTime time) {
        int hour = time.getHour();
        return hour >= Tariff.NIGHT_START_HOUR || hour < Tariff.NIGHT_END_HOUR;
    }
}
