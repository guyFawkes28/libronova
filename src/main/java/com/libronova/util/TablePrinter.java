package com.libronova.util;

import com.libronova.model.Book;
import com.libronova.model.Loan;
import com.libronova.model.Member;
import com.libronova.model.User;

import java.util.List;

public final class TablePrinter {
    private TablePrinter() {}

    public static String books(List<Book> books) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-14s %-20s %-18s %-14s %-7s %-7s %-10s %-10s%n",
                "ISBN", "TITULO", "AUTOR", "CATEGORIA", "TOTAL", "DISP", "PRECIO", "ESTADO"));
        for (Book b : books) {
            sb.append(String.format("%-14s %-20s %-18s %-14s %-7d %-7d %-10.2f %-10s%n",
                    b.getIsbn(), b.getTitulo(), b.getAutor(), b.getCategoria(),
                    b.getEjemplaresTotales(), b.getEjemplaresDisponibles(), b.getPrecioReferencia(),
                    b.isActivo() ? "[ACTIVO]" : "[INACTIVO]"));
        }
        return sb.toString();
    }

    public static String users(List<User> users) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-18s %-12s %-10s%n", "USERNAME", "ROL", "ESTADO"));
        for (User u : users) {
            sb.append(String.format("%-18s %-12s %-10s%n", u.getUsername(), u.getRole(), u.getEstado()));
        }
        return sb.toString();
    }

    public static String members(List<Member> members) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-6s %-20s %-16s %-10s%n", "ID", "NOMBRE", "DOCUMENTO", "ESTADO"));
        for (Member m : members) {
            sb.append(String.format("%-6d %-20s %-16s %-10s%n", m.getId(), m.getNombre(), m.getDocumento(), m.getEstado()));
        }
        return sb.toString();
    }

    public static String loans(List<Loan> loans) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-6s %-24s %-20s %-12s %-12s %-10s %-8s%n", "ID", "LIBRO", "SOCIO", "PRESTAMO", "LIMITE", "ESTADO", "MULTA"));
        for (Loan l : loans) {
            String libro = l.getLibroTitulo() == null || l.getLibroTitulo().isBlank() ? "ID:" + l.getBookId() : l.getLibroTitulo();
            String socio = l.getSocioNombre() == null || l.getSocioNombre().isBlank() ? "ID:" + l.getMemberId() : l.getSocioNombre();
            sb.append(String.format("%-6d %-24s %-20s %-12s %-12s %-10s %-8.2f%n",
                    l.getId(), libro, socio, l.getFechaPrestamo(), l.getFechaVencimiento(), l.getEstado(), l.getMulta()));
        }
        return sb.toString();
    }
}
