package com.libronova.service;

import com.libronova.config.AppConfig;
import com.libronova.config.DBConnection;
import com.libronova.dao.BookDao;
import com.libronova.dao.LoanDao;
import com.libronova.dao.MemberDao;
import com.libronova.exception.BusinessException;
import com.libronova.exception.NotFoundException;
import com.libronova.model.Book;
import com.libronova.model.Loan;
import com.libronova.model.Member;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class LoanService {
    private final DBConnection db;
    private final BookDao bookDao;
    private final MemberDao memberDao;
    private final LoanDao loanDao;
    private final AppConfig config;

    public LoanService(DBConnection db, BookDao bookDao, MemberDao memberDao, LoanDao loanDao, AppConfig config) {
        this.db = db; this.bookDao = bookDao; this.memberDao = memberDao; this.loanDao = loanDao; this.config = config;
    }

    public Loan prestar(Long bookId, Long memberId) throws SQLException {
        Member member = memberDao.findById(memberId).orElseThrow(() -> new NotFoundException("Socio no existe"));
        if (!"ACTIVO".equalsIgnoreCase(member.getEstado())) throw new BusinessException("Socio inactivo");
        try (Connection c = db.getConnection()) {
            c.setAutoCommit(false);
            try {
                int stockActual = getStockForUpdate(c, bookId);
                if (stockActual <= 0) throw new BusinessException("No hay stock disponible");
                Loan l = new Loan();
                l.setBookId(bookId); l.setMemberId(memberId); l.setFechaPrestamo(LocalDate.now());
                l.setFechaVencimiento(LocalDate.now().plusDays(config.getInt("diasPrestamo")));
                l.setEstado("PRESTADO"); l.setMulta(0);
                Loan saved = loanDao.create(c, l);
                bookDao.updateStock(c, bookId, stockActual - 1);
                c.commit();
                return saved;
            } catch (Exception e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public Loan devolver(Long loanId) throws SQLException {
        Loan loan = loanDao.findById(loanId).orElseThrow(() -> new NotFoundException("Préstamo no existe"));
        if ("DEVUELTO".equals(loan.getEstado())) throw new BusinessException("Préstamo ya devuelto");
        LocalDate hoy = LocalDate.now();
        double multa = calcularMulta(loan.getFechaVencimiento(), hoy);
        try (Connection c = db.getConnection()) {
            c.setAutoCommit(false);
            try {
                int stockActual = getStockForUpdate(c, loan.getBookId());
                loanDao.markReturned(c, loanId, hoy, multa);
                bookDao.updateStock(c, loan.getBookId(), stockActual + 1);
                c.commit();
                loan.setFechaDevolucion(hoy); loan.setMulta(multa); loan.setEstado("DEVUELTO");
                return loan;
            } catch (Exception e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public double calcularMulta(LocalDate vencimiento, LocalDate devolucion) {
        long dias = ChronoUnit.DAYS.between(vencimiento, devolucion);
        if (dias <= 0) return 0;
        return dias * config.getInt("multaPorDia");
    }

    public List<Loan> prestamosVencidos() throws SQLException {
        return loanDao.findOverdue(LocalDate.now());
    }

    private int getStockForUpdate(Connection c, Long bookId) throws SQLException {
        String sql = "SELECT ejemplares_disponibles FROM libros WHERE id=? FOR UPDATE";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new NotFoundException("Libro no existe");
                return rs.getInt("ejemplares_disponibles");
            }
        }
    }
}
