package com.elcacique.parking.repository;

import com.elcacique.parking.exception.InvalidRecordException;
import com.elcacique.parking.exception.StorageException;
import com.elcacique.parking.model.ParkingZone;
import com.elcacique.parking.model.Ticket;
import com.elcacique.parking.util.FileUtil;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CsvTicketRepository implements TicketRepository {

    private static final Pattern ID_PREFIX = Pattern.compile("^\\s*T-(\\d+)");
    private static final DateTimeFormatter BACKUP_STAMP = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final Path dataDir;
    private final Path ticketsFile;
    private final Path sequenceFile;
    private final ErrorLogger errorLogger;
    private long lastSequence;

    public CsvTicketRepository(Path dataDir, ErrorLogger errorLogger) {
        this.dataDir = dataDir;
        this.ticketsFile = dataDir.resolve("tickets.csv");
        this.sequenceFile = dataDir.resolve("sequence.dat");
        this.errorLogger = errorLogger;
    }

    @Override
    public LoadResult load() throws StorageException {
        try {
            Files.createDirectories(dataDir);
            lastSequence = readSequenceFile();
            if (!Files.exists(ticketsFile)) {
                FileUtil.writeAtomic(ticketsFile, List.of(TicketCsvMapper.HEADER));
                return new LoadResult(List.of(), List.of());
            }
            List<String> lines = readLines();
            updateSequenceFrom(lines);
            return parseLines(lines);
        } catch (IOException e) {
            throw new StorageException("No se pudo leer la carpeta de datos: " + e.getMessage(), e);
        }
    }

    @Override
    public void saveAll(List<Ticket> tickets) throws StorageException {
        List<String> lines = new ArrayList<>();
        lines.add(TicketCsvMapper.HEADER);
        for (Ticket ticket : tickets) {
            lines.add(TicketCsvMapper.toLine(ticket));
        }
        try {
            FileUtil.writeAtomic(ticketsFile, lines);
        } catch (IOException e) {
            throw new StorageException("No se pudo guardar tickets.csv. Si lo tiene abierto en otro programa, "
                    + "ciérrelo e intente de nuevo. Detalle: " + e.getMessage(), e);
        }
    }

    @Override
    public long nextSequence() throws StorageException {
        long next = lastSequence + 1;
        try {
            FileUtil.writeAtomic(sequenceFile, List.of(Long.toString(next)));
        } catch (IOException e) {
            throw new StorageException("No se pudo guardar el consecutivo de recibos: " + e.getMessage(), e);
        }
        lastSequence = next;
        return next;
    }

    private LoadResult parseLines(List<String> lines) throws IOException {
        List<Ticket> tickets = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        Set<String> activePlates = new HashSet<>();
        Map<ParkingZone, Integer> used = new EnumMap<>(ParkingZone.class);
        boolean headerSeen = false;
        int discarded = 0;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            String trimmed = line.strip();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            if (!headerSeen) {
                if (line.stripTrailing().equals(TicketCsvMapper.HEADER)) {
                    headerSeen = true;
                    continue;
                }
                return replaceInvalidFile();
            }
            try {
                Ticket ticket = TicketCsvMapper.parse(line);
                checkConsistency(ticket, ids, activePlates, used);
                tickets.add(ticket);
            } catch (InvalidRecordException e) {
                discarded++;
                errorLogger.log(i + 1, e.getMessage());
            }
        }
        if (discarded > 0) {
            warnings.add("Se descartaron " + discarded + " línea(s) dañada(s) de tickets.csv. "
                    + "El detalle quedó en datos/errores.log.");
        }
        return new LoadResult(tickets, warnings);
    }

    private void checkConsistency(Ticket ticket, Set<String> ids, Set<String> activePlates,
                                  Map<ParkingZone, Integer> used) throws InvalidRecordException {
        if (ids.contains(ticket.getId())) {
            throw new InvalidRecordException("El recibo " + ticket.getId() + " está repetido.");
        }
        if (ticket.isActive()) {
            String plate = ticket.getVehicle().getPlate();
            if (activePlates.contains(plate)) {
                throw new InvalidRecordException("La placa " + plate + " ya figura adentro en otra línea.");
            }
            ParkingZone zone = ticket.getVehicle().getZone();
            if (used.getOrDefault(zone, 0) >= zone.getCapacity()) {
                throw new InvalidRecordException("No hay cupo en la zona de " + zone.getLabel()
                        + " para cargar este vehículo.");
            }
            activePlates.add(plate);
            used.merge(zone, 1, Integer::sum);
        }
        ids.add(ticket.getId());
    }

    private LoadResult replaceInvalidFile() throws IOException {
        String stamp = LocalDateTime.now().format(BACKUP_STAMP);
        Path renamed = dataDir.resolve("tickets_invalido_" + stamp + ".csv");
        Files.move(ticketsFile, renamed);
        FileUtil.writeAtomic(ticketsFile, List.of(TicketCsvMapper.HEADER));
        String message = "El encabezado de tickets.csv no es el esperado. El archivo se renombró como "
                + renamed.getFileName() + " y se empezó con uno nuevo.";
        return new LoadResult(List.of(), List.of(message));
    }

    private List<String> readLines() throws IOException {
        String text = new String(Files.readAllBytes(ticketsFile), StandardCharsets.UTF_8);
        if (text.startsWith("\uFEFF")) {
            text = text.substring(1);
        }
        return text.lines().toList();
    }


    private void updateSequenceFrom(List<String> lines) {
        for (String line : lines) {
            Matcher matcher = ID_PREFIX.matcher(line);
            if (matcher.find()) {
                try {
                    lastSequence = Math.max(lastSequence, Long.parseLong(matcher.group(1)));
                } catch (NumberFormatException ignored) {

                }
            }
        }
    }

    private long readSequenceFile() {
        try {
            if (Files.exists(sequenceFile)) {
                return Long.parseLong(Files.readString(sequenceFile, StandardCharsets.UTF_8).strip());
            }
        } catch (IOException | NumberFormatException ignored) {

        }
        return 0;
    }
}
