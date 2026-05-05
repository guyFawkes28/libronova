package com.libronova.dao.jdbc;

import com.libronova.config.DBConnection;
import com.libronova.dao.LoanDao;
import com.libronova.model.Loan;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcLoanDao implements LoanDao {
    private final DBConnection db;

    public JdbcLoanDao(DBConnection db) { this.db = db; }

    @Override
    public Loan create(Connection c, Loan loan) throws SQLException {
        String sql = "INSERT INTO prestamos(libro_id,socio_id,fecha_prestamo,fecha_limite,estado,multa) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, loan.getBookId()); ps.setLong(2, loan.getMemberId()); ps.setDate(3, Date.valueOf(loan.getFechaPrestamo()));
            ps.setDate(4, Date.valueOf(loan.getFechaVencimiento())); ps.setString(5, loan.getEstado()); ps.setDouble(6, loan.getMulta());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) loan.setId(rs.getLong(1)); }
            return loan;
        }
    }

    @Override
    public Optional<Loan> findById(Long id) throws SQLException {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM prestamos WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public void markReturned(Connection c, Long loanId, LocalDate fechaDevolucion, double multa) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE prestamos SET estado='DEVUELTO',fecha_devolucion=?,multa=? WHERE id=?")) {
            ps.setDate(1, Date.valueOf(fechaDevolucion)); ps.setDouble(2, multa); ps.setLong(3, loanId); ps.executeUpdate();
        }
    }

    @Override
    public List<Loan> findOverdue(LocalDate today) throws SQLException {
        String sql = """
                SELECT p.*,
                       s.nombre AS socio_nombre,
                       l.titulo AS libro_titulo,
                       calcular_multa(p.fecha_limite, CURRENT_DATE) AS multa_calculada
                FROM prestamos p
                JOIN socios s ON s.id = p.socio_id
                JOIN libros l ON l.id = p.libro_id
                WHERE p.fecha_limite < ?
                  AND p.estado IN ('PRESTADO', 'VENCIDO')
                ORDER BY p.fecha_limite ASC
                """;
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(today));
            try (ResultSet rs = ps.executeQuery()) {
                List<Loan> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    private Loan map(ResultSet rs) throws SQLException {
        Loan l = new Loan();
        l.setId(rs.getLong("id")); l.setBookId(rs.getLong("libro_id")); l.setMemberId(rs.getLong("socio_id"));
        l.setFechaPrestamo(rs.getDate("fecha_prestamo").toLocalDate()); l.setFechaVencimiento(rs.getDate("fecha_limite").toLocalDate());
        Date d = rs.getDate("fecha_devolucion"); l.setFechaDevolucion(d == null ? null : d.toLocalDate()); l.setMulta(rs.getDouble("multa")); l.setEstado(rs.getString("estado"));
        try {
            l.setSocioNombre(rs.getString("socio_nombre"));
            l.setLibroTitulo(rs.getString("libro_titulo"));
            l.setMulta(rs.getDouble("multa_calculada"));
        } catch (SQLException ignored) {
            // campos de join no presentes en todas las consultas
        }
        return l;
    }
}
