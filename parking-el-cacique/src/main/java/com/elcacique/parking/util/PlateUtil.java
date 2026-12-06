package com.elcacique.parking.util;

import java.util.Locale;

public final class PlateUtil {

    private PlateUtil() {
    }


    public static String normalize(String rawPlate) {
        if (rawPlate == null) {
            return "";
        }
        return rawPlate.replaceAll("[\\s\\u00A0\\-\\u2010-\\u2015]", "").toUpperCase(Locale.ROOT);
    }
}
