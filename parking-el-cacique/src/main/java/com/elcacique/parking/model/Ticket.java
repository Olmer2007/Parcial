package com.elcacique.parking.model;

import com.elcacique.parking.exception.InvalidDateTimeException;
import com.elcacique.parking.util.DateTimeUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Ticket {

    private final String id;
    private final Vehicle vehicle;
    private final LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private BigDecimal kwh = Tariff.ZERO_KWH;
    private long value;
    private TicketStatus status = TicketStatus.ACTIVE;

    private Ticket(String id, Vehicle vehicle, LocalDateTime entryTime) {
        this.id = id;
        this.vehicle = vehicle;
        this.entryTime = entryTime;
    }

    public static Ticket open(String id, Vehicle vehicle, LocalDateTime entryTime) {
        return new Ticket(id, vehicle, entryTime);
    }

    public static Ticket restore(String id, Vehicle vehicle, LocalDateTime entryTime, LocalDateTime exitTime,
                                 BigDecimal kwh, long value, TicketStatus status) {
        Ticket ticket = new Ticket(id, vehicle, entryTime);
        ticket.exitTime = exitTime;
        ticket.kwh = kwh;
        ticket.value = value;
        ticket.status = status;
        return ticket;
    }

    public void ensureNotBeforeEntry(LocalDateTime time) throws InvalidDateTimeException {
        if (time.isBefore(entryTime)) {
            throw new InvalidDateTimeException("La fecha y hora indicada (" + DateTimeUtil.format(time)
                    + ") es anterior al ingreso (" + DateTimeUtil.format(entryTime)
                    + "). Nadie puede salir antes de haber entrado.");
        }
    }

    public void close(LocalDateTime exit, BigDecimal kwh, long value) throws InvalidDateTimeException {
        requireActive();
        ensureNotBeforeEntry(exit);
        this.exitTime = exit;
        this.kwh = kwh;
        this.value = value;
        this.status = TicketStatus.CLOSED;
    }

    public void cancel(LocalDateTime time) throws InvalidDateTimeException {
        requireActive();
        ensureNotBeforeEntry(time);
        this.exitTime = time;
        this.kwh = Tariff.ZERO_KWH;
        this.value = 0;
        this.status = TicketStatus.CANCELLED;
    }


    public void revertToActive() {
        this.exitTime = null;
        this.kwh = Tariff.ZERO_KWH;
        this.value = 0;
        this.status = TicketStatus.ACTIVE;
    }

    private void requireActive() {
        if (status != TicketStatus.ACTIVE) {
            throw new IllegalStateException("The ticket " + id + " is not active.");
        }
    }

    public boolean isActive() {
        return status == TicketStatus.ACTIVE;
    }

    public String getId() {
        return id;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public BigDecimal getKwh() {
        return kwh;
    }

    public long getValue() {
        return value;
    }

    public TicketStatus getStatus() {
        return status;
    }
}
