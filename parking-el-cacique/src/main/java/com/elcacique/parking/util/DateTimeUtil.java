package com.elcacique.parking.util;

import com.elcacique.parking.exception.InvalidDateTimeException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

public final class DateTimeUtil {

    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm")
            .withResolverStyle(ResolverStyle.STRICT).withLocale(Locale.ROOT);
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT).withLocale(Locale.ROOT);
    public static final DateTimeFormatter FILE_DATE = DateTimeFormatter.ofPattern("uuuu-MM-dd")
            .withLocale(Locale.ROOT);

    private DateTimeUtil() {
    }

    public static LocalDateTime now() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
    }

    public static String format(LocalDateTime dateTime) {
        return dateTime.format(DATE_TIME);
    }

    public static LocalDateTime parse(String text) throws InvalidDateTimeException {
        if (text == null || text.isBlank()) {
            throw new InvalidDateTimeException("Escriba la fecha y la hora con el formato dd/MM/yyyy HH:mm.");
        }
        try {
            return LocalDateTime.parse(text.strip(), DATE_TIME);
        } catch (DateTimeParseException e) {
            throw new InvalidDateTimeException("La fecha y hora «" + text.strip()
                    + "» no es válida. Use el formato dd/MM/yyyy HH:mm.");
        }
    }
}
