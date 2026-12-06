package com.elcacique.parking.repository;

import com.elcacique.parking.exception.StorageException;
import com.elcacique.parking.model.CashClose;

import java.nio.file.Path;

public interface CashCloseRepository {

    Path save(CashClose close) throws StorageException;
}
