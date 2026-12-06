package com.elcacique.parking.repository;

import com.elcacique.parking.model.Ticket;

import java.util.List;

public record LoadResult(List<Ticket> tickets, List<String> warnings) {
}
