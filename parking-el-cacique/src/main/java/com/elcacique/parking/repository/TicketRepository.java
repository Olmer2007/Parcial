package com.elcacique.parking.repository;

import com.elcacique.parking.exception.StorageException;
import com.elcacique.parking.model.Ticket;

import java.util.List;


public interface TicketRepository {

    LoadResult load() throws StorageException;

    void saveAll(List<Ticket> tickets) throws StorageException;


    long nextSequence() throws StorageException;
}
