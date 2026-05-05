package com.libronova.controller;

import com.libronova.model.Book;
import com.libronova.service.BookService;
import com.libronova.util.AppLogger;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class BookController {
    private static final Logger LOG = AppLogger.get();
    private final BookService service;

    public BookController(BookService service) { this.service = service; }

    public Book create(Book b) throws SQLException {
        LOG.info("HTTP POST /books");
        return service.create(b);
    }

    public Book update(Book b) throws SQLException {
        LOG.info("HTTP PATCH /books/" + b.getId());
        return service.update(b);
    }

    public void delete(Long id) throws SQLException {
        LOG.info("HTTP DELETE /books/" + id);
        service.delete(id);
    }

    public List<Book> list() throws SQLException {
        LOG.info("HTTP GET /books");
        return service.listAll();
    }

    public List<Book> filterByAutor(String autor) throws SQLException {
        LOG.info("HTTP GET /books?autor=" + autor);
        return service.filterByAutor(autor);
    }

    public List<Book> filterByCategoria(String categoria) throws SQLException {
        LOG.info("HTTP GET /books?categoria=" + categoria);
        return service.filterByCategoria(categoria);
    }

    public boolean existsByIsbn(String isbn) throws SQLException {
        LOG.info("HTTP GET /books/exists?isbn=" + isbn);
        return service.existsByIsbn(isbn);
    }
}
