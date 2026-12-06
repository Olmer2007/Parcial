package com.elcacique.parking.repository;

import com.elcacique.parking.exception.StorageException;
import com.elcacique.parking.model.CashClose;
import com.elcacique.parking.model.VehicleType;
import com.elcacique.parking.util.DateTimeUtil;
import com.elcacique.parking.util.FileUtil;

import java.io.IOException;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TextCashCloseRepository implements CashCloseRepository {

    private final Path dataDir;

    public TextCashCloseRepository(Path dataDir) {
        this.dataDir = dataDir;
    }

    @Override
    public Path save(CashClose close) throws StorageException {
        Path file = dataDir.resolve("cierre_" + close.getDate().format(DateTimeUtil.FILE_DATE) + ".txt");
        List<String> lines = new ArrayList<>();
        lines.add("CIERRE;" + close.getDate().format(DateTimeUtil.DATE));
        for (VehicleType type : VehicleType.values()) {
            lines.add(type.getFileName() + ";" + close.getCount(type) + ";" + close.getValue(type));
        }
        lines.add("ENERGIA;" + close.getTotalKwh().setScale(1, RoundingMode.HALF_UP).toPlainString()
                + ";" + close.getEnergyValue());
        lines.add("TOTAL;" + close.getTotalCount() + ";" + close.getTotalValue());
        try {
            FileUtil.writeAtomic(file, lines);
        } catch (IOException e) {
            throw new StorageException("No se pudo guardar el cierre de caja: " + e.getMessage(), e);
        }
        return file;
    }
}
