package com.libronova.service;

import com.libronova.dao.BookDao;
import com.libronova.exception.BusinessException;
import com.libronova.exception.NotFoundException;
import com.libronova.model.Book;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class BookService {
    private final BookDao bookDao;

    public BookService(BookDao bookDao) { this.bookDao = bookDao; }

    public Book create(Book b) throws SQLException {
        if (bookDao.findByIsbn(b.getIsbn()).isPresent()) throw new BusinessException("ISBN duplicado");
        validateBookData(b);
        b.setCreatedAt(LocalDateTime.now());
        return bookDao.create(b);
    }

    public Book update(Book b) throws SQLException {
        validateBookData(b);
        return bookDao.update(b);
    }

    public Book getById(Long id) throws SQLException {
        return bookDao.findById(id).orElseThrow(() -> new NotFoundException("Libro no existe"));
    }

    public void delete(Long id) throws SQLException {
        bookDao.findById(id).orElseThrow(() -> new NotFoundException("Libro no existe"));
        bookDao.deleteById(id);
    }

    public List<Book> listAll() throws SQLException { return bookDao.findAll(); }
    public List<Book> filterByAutor(String autor) throws SQLException { return bookDao.findByAutor(autor); }
    public List<Book> filterByCategoria(String categoria) throws SQLException { return bookDao.findByCategoria(categoria); }
    public boolean existsByIsbn(String isbn) throws SQLException { return bookDao.findByIsbn(isbn).isPresent(); }

    private void validateBookData(Book b) {
        if (b.getEjemplaresTotales() <= 0) throw new BusinessException("Ejemplares totales debe ser mayor que 0");
        if (b.getEjemplaresDisponibles() < 0) throw new BusinessException("Ejemplares disponibles no puede ser negativo");
        if (b.getEjemplaresDisponibles() > b.getEjemplaresTotales()) {
            throw new BusinessException("Ejemplares disponibles no puede ser mayor a ejemplares totales");
        }
        if (b.getPrecioReferencia() <= 0) throw new BusinessException("Precio referencia debe ser mayor que 0");
    }
}
