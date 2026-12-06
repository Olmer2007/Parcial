package com.elcacique.parking.exception;

public class StorageException extends ParkingException {

    public StorageException(String message) {
        super(message);
    }

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
