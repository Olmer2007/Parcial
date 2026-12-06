package com.elcacique.parking.service;

import com.elcacique.parking.exception.InvalidEnergyException;
import com.elcacique.parking.exception.NoCapacityException;
import com.elcacique.parking.exception.ParkingException;
import com.elcacique.parking.exception.StorageException;
import com.elcacique.parking.exception.VehicleAlreadyInsideException;
import com.elcacique.parking.exception.VehicleNotInsideException;
import com.elcacique.parking.model.BillDetail;
import com.elcacique.parking.model.CashClose;
import com.elcacique.parking.model.ParkingZone;
import com.elcacique.parking.model.Ticket;
import com.elcacique.parking.model.Vehicle;
import com.elcacique.parking.model.VehicleFactory;
import com.elcacique.parking.model.VehicleType;
import com.elcacique.parking.repository.CashCloseRepository;
import com.elcacique.parking.repository.LoadResult;
import com.elcacique.parking.repository.TicketRepository;
import com.elcacique.parking.util.EnergyParser;
import com.elcacique.parking.util.PlateUtil;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class ParkingService {

    private final TicketRepository ticketRepository;
    private final CashCloseRepository cashCloseRepository;
    private final FeeCalculator feeCalculator;
    private final List<Ticket> tickets = new ArrayList<>();
    private final List<String> startupWarnings;

    public ParkingService(TicketRepository ticketRepository, CashCloseRepository cashCloseRepository,
                          FeeCalculator feeCalculator) throws StorageException {
        this.ticketRepository = ticketRepository;
        this.cashCloseRepository = cashCloseRepository;
        this.feeCalculator = feeCalculator;
        LoadResult result = ticketRepository.load();
        this.tickets.addAll(result.tickets());
        this.startupWarnings = result.warnings();
    }

    public List<String> getStartupWarnings() {
        return startupWarnings;
    }

    public Ticket checkIn(VehicleType type, String rawPlate, boolean electric, LocalDateTime time)
            throws ParkingException {
        Vehicle vehicle = VehicleFactory.create(type, rawPlate, electric);
        if (findActiveByNormalizedPlate(vehicle.getPlate()).isPresent()) {
            throw new VehicleAlreadyInsideException(
                    "El vehículo con placa " + vehicle.getPlate() + " ya está dentro del parqueadero.");
        }
        ParkingZone zone = vehicle.getZone();
        if (getFreeSpots(zone) <= 0) {
            throw new NoCapacityException("No hay puestos libres para " + zone.getLabel()
                    + " (capacidad: " + zone.getCapacity() + ").");
        }
        String id = String.format(Locale.ROOT, "T-%04d", ticketRepository.nextSequence());
        Ticket ticket = Ticket.open(id, vehicle, time);
        tickets.add(ticket);
        try {
            ticketRepository.saveAll(tickets);
        } catch (StorageException e) {
            tickets.remove(ticket);
            throw e;
        }
        return ticket;
    }


    public BillDetail previewCheckOut(String rawPlate, LocalDateTime exitTime, String kwhText)
            throws ParkingException {
        Ticket ticket = requireActive(rawPlate);
        ticket.ensureNotBeforeEntry(exitTime);
        BigDecimal kwh = resolveKwh(ticket, kwhText);
        return feeCalculator.calculate(ticket.getVehicle(), ticket.getEntryTime(), exitTime, kwh);
    }

    public BillDetail checkOut(String rawPlate, LocalDateTime exitTime, String kwhText) throws ParkingException {
        Ticket ticket = requireActive(rawPlate);
        ticket.ensureNotBeforeEntry(exitTime);
        BigDecimal kwh = resolveKwh(ticket, kwhText);
        BillDetail detail = feeCalculator.calculate(ticket.getVehicle(), ticket.getEntryTime(), exitTime, kwh);
        ticket.close(exitTime, detail.kwh(), detail.total());
        try {
            ticketRepository.saveAll(tickets);
        } catch (StorageException e) {
            ticket.revertToActive();
            throw e;
        }
        return detail;
    }

    public void cancel(String rawPlate, LocalDateTime time) throws ParkingException {
        Ticket ticket = requireActive(rawPlate);
        ticket.cancel(time);
        try {
            ticketRepository.saveAll(tickets);
        } catch (StorageException e) {
            ticket.revertToActive();
            throw e;
        }
    }

    public CashClose buildCashClose(LocalDate date) {
        return CashClose.build(date, tickets);
    }

    public Path saveCashClose(CashClose close) throws StorageException {
        return cashCloseRepository.save(close);
    }

    public List<Ticket> getActiveTickets() {
        return tickets.stream()
                .filter(Ticket::isActive)
                .sorted(Comparator.comparing(Ticket::getEntryTime).thenComparing(Ticket::getId))
                .toList();
    }

    public int getFreeSpots(ParkingZone zone) {
        long used = tickets.stream().filter(t -> t.isActive() && t.getVehicle().getZone() == zone).count();
        return Math.max(0, zone.getCapacity() - (int) used);
    }

    public Optional<Ticket> findActive(String rawPlate) {
        return findActiveByNormalizedPlate(PlateUtil.normalize(rawPlate));
    }

    private Optional<Ticket> findActiveByNormalizedPlate(String plate) {
        return tickets.stream()
                .filter(t -> t.isActive() && t.getVehicle().getPlate().equals(plate))
                .findFirst();
    }

    private Ticket requireActive(String rawPlate) throws VehicleNotInsideException {
        String plate = PlateUtil.normalize(rawPlate);
        if (plate.isEmpty()) {
            throw new VehicleNotInsideException("Escriba la placa del vehículo.");
        }
        return findActiveByNormalizedPlate(plate).orElseThrow(() -> new VehicleNotInsideException(
                "La placa " + plate + " no se encuentra dentro del parqueadero."));
    }

    private BigDecimal resolveKwh(Ticket ticket, String kwhText) throws InvalidEnergyException {
        BigDecimal kwh = EnergyParser.parse(kwhText);
        if (!ticket.getVehicle().isElectric() && kwh.signum() > 0) {
            throw new InvalidEnergyException("Un vehículo que no es eléctrico no puede tener kWh.");
        }
        return kwh;
    }
}
