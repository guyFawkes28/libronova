package com.libronova.service;

import com.libronova.dao.BookDao;
import com.libronova.exception.BusinessException;
import com.libronova.model.Book;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BookServiceTest {
    @Test
    void shouldFailOnDuplicateIsbn() {
        BookDao dao = new FakeBookDao();
        BookService service = new BookService(dao);
        Book b = new Book("123", "A", "B", "C", 1, 1, 10, true, LocalDateTime.now());
        assertThrows(BusinessException.class, () -> {
            service.create(b);
            service.create(b);
        });
    }

    @Test
    void shouldFailOnNegativeStock() {
        BookService service = new BookService(new FakeBookDao());
        Book b = new Book("999", "A", "B", "C", 1, -1, 10, true, LocalDateTime.now());
        assertThrows(BusinessException.class, () -> service.create(b));
    }

    static class FakeBookDao implements BookDao {
        private final List<Book> books = new ArrayList<>();
        @Override public Book create(Book book) { books.add(book); return book; }
        @Override public Book update(Book book) { return book; }
        @Override public void deleteById(Long id) {}
        @Override public Optional<Book> findById(Long id) { return Optional.empty(); }
        @Override public Optional<Book> findByIsbn(String isbn) { return books.stream().filter(b -> b.getIsbn().equals(isbn)).findFirst(); }
        @Override public List<Book> findAll() { return books; }
        @Override public List<Book> findByAutor(String autor) { return List.of(); }
        @Override public List<Book> findByCategoria(String categoria) { return List.of(); }
        @Override public void updateStock(Connection connection, Long bookId, int nuevoStock) throws SQLException {}
    }
}
