package com.libronova.service;

import com.libronova.model.Book;
import com.libronova.model.Loan;
import com.libronova.model.Member;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ExportService {
    public Path exportBooks(List<Book> books, String file) throws IOException {
        StringBuilder csv = new StringBuilder("ISBN;TITULO;AUTOR;CATEGORIA;EJEMPLARES_TOTALES;EJEMPLARES_DISPONIBLES;PRECIO;ESTADO\n");
        for (Book b : books) {
            csv.append(b.getIsbn()).append(";").append(b.getTitulo()).append(";").append(b.getAutor()).append(";")
                    .append(b.getCategoria()).append(";").append(b.getEjemplaresTotales()).append(";")
                    .append(b.getEjemplaresDisponibles()).append(";").append((long) b.getPrecioReferencia()).append(";")
                    .append(b.isActivo() ? "ACTIVO" : "INACTIVO").append("\n");
        }
        Path p = Path.of(file);
        Files.writeString(p, csv.toString());
        return p;
    }

    public Path exportOverdues(List<Loan> loans, String file) throws IOException {
        StringBuilder csv = new StringBuilder("ID_PRESTAMO;SOCIO;LIBRO;FECHA_PRESTAMO;FECHA_LIMITE;FECHA_DEVOLUCION;MULTA;ESTADO\n");
        for (Loan l : loans) {
            csv.append(l.getId()).append(";").append(l.getSocioNombre()).append(";").append(l.getLibroTitulo()).append(";")
                    .append(l.getFechaPrestamo()).append(";").append(l.getFechaVencimiento()).append(";")
                    .append(l.getFechaDevolucion() == null ? "" : l.getFechaDevolucion()).append(";")
                    .append((long) l.getMulta()).append(";")
                    .append("VENCIDO").append("\n");
        }
        Path p = Path.of(file);
        Files.writeString(p, csv.toString());
        return p;
    }

    public Path exportMembers(List<Member> members, String file) throws IOException {
        StringBuilder csv = new StringBuilder("ID;NOMBRE;DOCUMENTO;EMAIL;TELEFONO;ESTADO\n");
        for (Member m : members) {
            csv.append(m.getId()).append(";")
                    .append(m.getNombre()).append(";")
                    .append(m.getDocumento()).append(";")
                    .append(m.getEmail() == null ? "" : m.getEmail()).append(";")
                    .append(m.getTelefono() == null ? "" : m.getTelefono()).append(";")
                    .append(m.getEstado()).append("\n");
        }
        Path p = Path.of(file);
        Files.writeString(p, csv.toString());
        return p;
    }
}
