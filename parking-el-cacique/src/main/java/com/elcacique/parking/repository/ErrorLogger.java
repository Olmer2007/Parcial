package com.elcacique.parking.repository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;


public class ErrorLogger {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm:ss")
            .withLocale(Locale.ROOT);

    private final Path logFile;

    public ErrorLogger(Path logFile) {
        this.logFile = logFile;
    }

    public void log(int lineNumber, String reason) {
        String entry = "[" + LocalDateTime.now().format(STAMP) + "] tickets.csv línea " + lineNumber + ": " + reason;
        try {
            Files.createDirectories(logFile.toAbsolutePath().getParent());
            Files.writeString(logFile, entry + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Could not write to the error log: " + e.getMessage());
        }
    }
}
