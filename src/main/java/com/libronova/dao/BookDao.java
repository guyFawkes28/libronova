package com.libronova.dao;

import com.libronova.model.Book;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface BookDao {
    Book create(Book book) throws SQLException;
    Book update(Book book) throws SQLException;
    void deleteById(Long id) throws SQLException;
    Optional<Book> findById(Long id) throws SQLException;
    Optional<Book> findByIsbn(String isbn) throws SQLException;
    List<Book> findAll() throws SQLException;
    List<Book> findByAutor(String autor) throws SQLException;
    List<Book> findByCategoria(String categoria) throws SQLException;
    void updateStock(Connection connection, Long bookId, int nuevoStock) throws SQLException;
}
