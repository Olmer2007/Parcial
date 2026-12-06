package com.elcacique.parking.model;

public enum TicketStatus {
    ACTIVE("ACTIVO"),
    CLOSED("CERRADO"),
    CANCELLED("ANULADO");

    private final String fileName;

    TicketStatus(String fileName) {
        this.fileName = fileName;
    }

    public String getFileName() {
        return fileName;
    }

    public static TicketStatus fromFileName(String name) {
        for (TicketStatus status : values()) {
            if (status.fileName.equals(name)) {
                return status;
            }
        }
        return null;
    }
}
