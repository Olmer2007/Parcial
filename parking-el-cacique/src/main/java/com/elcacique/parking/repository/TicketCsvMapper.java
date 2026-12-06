package com.elcacique.parking.repository;

import com.elcacique.parking.exception.InvalidDateTimeException;
import com.elcacique.parking.exception.InvalidRecordException;
import com.elcacique.parking.exception.ParkingException;
import com.elcacique.parking.model.Tariff;
import com.elcacique.parking.model.Ticket;
import com.elcacique.parking.model.TicketStatus;
import com.elcacique.parking.model.Vehicle;
import com.elcacique.parking.model.VehicleFactory;
import com.elcacique.parking.model.VehicleType;
import com.elcacique.parking.util.DateTimeUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;


public final class TicketCsvMapper {

    public static final String HEADER = "ID;PLACA;TIPO;ELECTRICO;INGRESO;SALIDA;KWH;VALOR;ESTADO";
    private static final String SEPARATOR = ";";
    private static final String EMPTY = "-";
    private static final int FIELD_COUNT = 9;

    private TicketCsvMapper() {
    }

    public static String toLine(Ticket ticket) {
        boolean active = ticket.isActive();
        String exit = active ? EMPTY : DateTimeUtil.format(ticket.getExitTime());
        String kwh = active ? EMPTY : ticket.getKwh().setScale(1, RoundingMode.HALF_UP).toPlainString();
        String value = active ? EMPTY : Long.toString(ticket.getValue());
        return String.join(SEPARATOR,
                ticket.getId(),
                ticket.getVehicle().getPlate(),
                ticket.getVehicle().getType().getFileName(),
                ticket.getVehicle().isElectric() ? "S" : "N",
                DateTimeUtil.format(ticket.getEntryTime()),
                exit, kwh, value,
                ticket.getStatus().getFileName());
    }

    public static Ticket parse(String line) throws InvalidRecordException {
        String[] f = line.split(SEPARATOR, -1);
        if (f.length != FIELD_COUNT) {
            throw new InvalidRecordException("Se esperaban " + FIELD_COUNT + " campos y hay " + f.length + ".");
        }
        for (int i = 0; i < f.length; i++) {
            f[i] = f[i].strip();
        }
        String id = f[0];
        if (!id.matches("T-\\d{4,}")) {
            throw new InvalidRecordException("ID de recibo inválido «" + id + "».");
        }
        VehicleType type = VehicleType.fromFileName(f[2]);
        if (type == null) {
            throw new InvalidRecordException("TIPO inválido «" + f[2] + "».");
        }
        boolean electric;
        if (f[3].equals("S")) {
            electric = true;
        } else if (f[3].equals("N")) {
            electric = false;
        } else {
            throw new InvalidRecordException("ELECTRICO debe ser S o N, no «" + f[3] + "».");
        }
        Vehicle vehicle;
        try {
            vehicle = VehicleFactory.create(type, f[1], electric);
        } catch (ParkingException e) {
            throw new InvalidRecordException(e.getMessage());
        }
        LocalDateTime entry = parseDate(f[4], "INGRESO");
        TicketStatus status = TicketStatus.fromFileName(f[8]);
        if (status == null) {
            throw new InvalidRecordException("ESTADO inválido «" + f[8] + "».");
        }

        if (status == TicketStatus.ACTIVE) {
            if (!f[5].equals(EMPTY) || !f[6].equals(EMPTY) || !f[7].equals(EMPTY)) {
                throw new InvalidRecordException("Un registro ACTIVO debe llevar - en SALIDA, KWH y VALOR.");
            }
            return Ticket.open(id, vehicle, entry);
        }

        LocalDateTime exit = parseDate(f[5], "SALIDA");
        if (exit.isBefore(entry)) {
            throw new InvalidRecordException("La SALIDA es anterior al INGRESO.");
        }
        BigDecimal kwh = parseKwh(f[6]);
        long value = parseValue(f[7]);
        if (!electric && kwh.signum() > 0) {
            throw new InvalidRecordException("Un vehículo que no es eléctrico no puede tener kWh.");
        }
        if (status == TicketStatus.CANCELLED && (kwh.signum() != 0 || value != 0)) {
            throw new InvalidRecordException("Un registro ANULADO debe tener KWH 0.0 y VALOR 0.");
        }
        return Ticket.restore(id, vehicle, entry, exit, kwh, value, status);
    }

    private static LocalDateTime parseDate(String text, String field) throws InvalidRecordException {
        try {
            return DateTimeUtil.parse(text);
        } catch (InvalidDateTimeException e) {
            throw new InvalidRecordException("Fecha inválida en " + field + ": «" + text + "».");
        }
    }

    private static BigDecimal parseKwh(String text) throws InvalidRecordException {
        if (!text.matches("\\d+\\.\\d")) {
            throw new InvalidRecordException("KWH debe tener un decimal y punto (ej. 12.5), no «" + text + "».");
        }
        BigDecimal kwh = new BigDecimal(text);
        if (kwh.compareTo(Tariff.MAX_KWH) > 0) {
            throw new InvalidRecordException("KWH supera el máximo de " + Tariff.MAX_KWH + ".");
        }
        return kwh;
    }

    private static long parseValue(String text) throws InvalidRecordException {
        if (!text.matches("\\d{1,12}")) {
            throw new InvalidRecordException("VALOR inválido «" + text + "».");
        }
        return Long.parseLong(text);
    }
}
