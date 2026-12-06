package com.elcacique.parking.ui;

import com.elcacique.parking.model.BillDetail;
import com.elcacique.parking.model.CashClose;
import com.elcacique.parking.model.Tariff;
import com.elcacique.parking.model.VehicleType;

import java.nio.file.Path;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

final class BillFormatter {

    private static final DecimalFormat MONEY = new DecimalFormat("#,##0", symbols());

    private BillFormatter() {
    }

    private static DecimalFormatSymbols symbols() {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.ROOT);
        symbols.setGroupingSeparator('.');
        return symbols;
    }

    static String money(long value) {
        return "$" + MONEY.format(value);
    }

    static String duration(long minutes) {
        long hours = minutes / 60;
        long rest = minutes % 60;
        return hours > 0 ? hours + " h " + rest + " min" : rest + " min";
    }

    static String format(String title, BillDetail d) {
        StringBuilder text = new StringBuilder(title).append("\n\n");
        text.append("Tiempo: ").append(duration(d.minutes())).append('\n');
        if (d.minutes() <= Tariff.FREE_MINUTES) {
            text.append("(Los primeros ").append(Tariff.FREE_MINUTES).append(" minutos son gratis)\n");
        }
        text.append("Fracciones cobradas: ").append(d.fractions()).append('\n');
        text.append("Fracciones nocturnas: ").append(d.nightFractions()).append('\n');
        text.append("Parqueo: ").append(money(d.parkingValue())).append('\n');
        text.append("Descuento eléctrico: -").append(money(d.discount())).append('\n');
        text.append("Energía (").append(d.kwh().toPlainString().replace('.', ',')).append(" kWh): ")
                .append(money(d.energyValue())).append('\n');
        text.append("Subtotal: ").append(money(d.subtotal())).append("\n\n");
        text.append("TOTAL A PAGAR: ").append(money(d.total()));
        return text.toString();
    }

    static String formatClose(CashClose close, Path file) {
        StringBuilder text = new StringBuilder();
        for (VehicleType type : VehicleType.values()) {
            text.append(type.getDisplayName()).append(": ").append(close.getCount(type))
                    .append(" — ").append(money(close.getValue(type))).append('\n');
        }
        text.append("Energía: ").append(close.getTotalKwh().toPlainString().replace('.', ','))
                .append(" kWh — ").append(money(close.getEnergyValue())).append(" (incluida en lo anterior)\n");
        text.append("TOTAL: ").append(close.getTotalCount()).append(" — ")
                .append(money(close.getTotalValue())).append("\n\n");
        text.append("Archivo generado: ").append(file.toString());
        return text.toString();
    }
}
