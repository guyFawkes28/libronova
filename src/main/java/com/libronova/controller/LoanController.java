package com.libronova.controller;

import com.libronova.model.Loan;
import com.libronova.service.LoanService;
import com.libronova.util.AppLogger;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class LoanController {
    private static final Logger LOG = AppLogger.get();
    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    public Loan prestar(Long libroId, Long socioId) throws SQLException {
        LOG.info("HTTP POST /prestamos");
        return service.prestar(libroId, socioId);
    }

    public Loan devolver(Long prestamoId) throws SQLException {
        LOG.info("HTTP PATCH /prestamos/" + prestamoId + "/devolucion");
        return service.devolver(prestamoId);
    }

    public List<Loan> vencidos() throws SQLException {
        LOG.info("HTTP GET /prestamos/vencidos");
        return service.prestamosVencidos();
    }
}
