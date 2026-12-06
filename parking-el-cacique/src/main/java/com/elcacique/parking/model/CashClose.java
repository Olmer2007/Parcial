package com.elcacique.parking.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;


public final class CashClose {

    private final LocalDate date;
    private final Map<VehicleType, Integer> counts = new EnumMap<>(VehicleType.class);
    private final Map<VehicleType, Long> values = new EnumMap<>(VehicleType.class);
    private BigDecimal totalKwh = Tariff.ZERO_KWH;
    private long energyValue;

    private CashClose(LocalDate date) {
        this.date = date;
        for (VehicleType type : VehicleType.values()) {
            counts.put(type, 0);
            values.put(type, 0L);
        }
    }

    public static CashClose build(LocalDate date, List<Ticket> tickets) {
        CashClose close = new CashClose(date);
        for (Ticket ticket : tickets) {
            if (ticket.getStatus() == TicketStatus.CLOSED && ticket.getExitTime() != null
                    && ticket.getExitTime().toLocalDate().equals(date)) {
                close.add(ticket);
            }
        }
        return close;
    }

    private void add(Ticket ticket) {
        VehicleType type = ticket.getVehicle().getType();
        counts.merge(type, 1, Integer::sum);
        values.merge(type, ticket.getValue(), Long::sum);
        totalKwh = totalKwh.add(ticket.getKwh());
        energyValue += Tariff.energyValue(ticket.getKwh());
    }

    public LocalDate getDate() {
        return date;
    }

    public int getCount(VehicleType type) {
        return counts.get(type);
    }

    public long getValue(VehicleType type) {
        return values.get(type);
    }

    public int getTotalCount() {
        return counts.values().stream().mapToInt(Integer::intValue).sum();
    }

    public long getTotalValue() {
        return values.values().stream().mapToLong(Long::longValue).sum();
    }

    public BigDecimal getTotalKwh() {
        return totalKwh;
    }

    public long getEnergyValue() {
        return energyValue;
    }
}
