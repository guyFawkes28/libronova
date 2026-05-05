package com.libronova.service;

import com.libronova.config.AppConfig;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoanServiceTest {
    @Test
    void calcularMultaDebeSerCeroEnFecha() {
        LoanService service = new LoanService(null, null, null, null, new AppConfig());
        assertEquals(0, service.calcularMulta(LocalDate.now(), LocalDate.now()));
    }

    @Test
    void calcularMultaConRetraso() {
        LoanService service = new LoanService(null, null, null, null, new AppConfig());
        double multa = service.calcularMulta(LocalDate.now().minusDays(3), LocalDate.now());
        assertTrue(multa > 0);
        assertEquals(4500, multa);
    }
}
