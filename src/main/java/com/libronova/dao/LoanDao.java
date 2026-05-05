package com.libronova.dao;

import com.libronova.model.Loan;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoanDao {
    Loan create(Connection connection, Loan loan) throws SQLException;
    Optional<Loan> findById(Long id) throws SQLException;
    void markReturned(Connection connection, Long loanId, LocalDate fechaDevolucion, double multa) throws SQLException;
    List<Loan> findOverdue(LocalDate today) throws SQLException;
}
