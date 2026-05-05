package com.libronova.dao.jdbc;

import com.libronova.config.DBConnection;
import com.libronova.dao.BookDao;
import com.libronova.exception.NotFoundException;
import com.libronova.model.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcBookDao implements BookDao {
    private final DBConnection db;

    public JdbcBookDao(DBConnection db) { this.db = db; }

    @Override
    public Book create(Book book) throws SQLException {
        String sql = "INSERT INTO libros(isbn,titulo,autor,categoria,ejemplares_totales,ejemplares_disponibles,precio_referencia,is_activo,created_at) VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, book.getIsbn()); ps.setString(2, book.getTitulo()); ps.setString(3, book.getAutor()); ps.setString(4, book.getCategoria());
            ps.setInt(5, book.getEjemplaresTotales()); ps.setInt(6, book.getEjemplaresDisponibles()); ps.setDouble(7, book.getPrecioReferencia());
            ps.setBoolean(8, book.isActivo()); ps.setTimestamp(9, Timestamp.valueOf(book.getCreatedAt())); ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) book.setId(rs.getLong(1)); }
            return book;
        }
    }

    @Override
    public Book update(Book book) throws SQLException {
        String sql = "UPDATE libros SET titulo=?,autor=?,categoria=?,ejemplares_totales=?,ejemplares_disponibles=?,precio_referencia=?,is_activo=? WHERE id=?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, book.getTitulo()); ps.setString(2, book.getAutor()); ps.setString(3, book.getCategoria());
            ps.setInt(4, book.getEjemplaresTotales()); ps.setInt(5, book.getEjemplaresDisponibles()); ps.setDouble(6, book.getPrecioReferencia());
            ps.setBoolean(7, book.isActivo()); ps.setLong(8, book.getId());
            int updated = ps.executeUpdate();
            if (updated == 0) throw new NotFoundException("Libro no existe");
            return book;
        }
    }

    @Override
    public void deleteById(Long id) throws SQLException {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM libros WHERE id=?")) {
            ps.setLong(1, id);
            int deleted = ps.executeUpdate();
            if (deleted == 0) throw new NotFoundException("Libro no existe");
        }
    }

    @Override public Optional<Book> findById(Long id) throws SQLException { return findOne("SELECT * FROM libros WHERE id=?", id); }
    @Override public Optional<Book> findByIsbn(String isbn) throws SQLException { return findOne("SELECT * FROM libros WHERE isbn=?", isbn); }
    @Override public List<Book> findByAutor(String autor) throws SQLException { return findMany("SELECT * FROM libros WHERE autor=?", autor); }
    @Override public List<Book> findByCategoria(String categoria) throws SQLException { return findMany("SELECT * FROM libros WHERE categoria=?", categoria); }
    @Override public List<Book> findAll() throws SQLException { return findMany("SELECT * FROM libros", null); }

    @Override
    public void updateStock(Connection c, Long bookId, int nuevoStock) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE libros SET ejemplares_disponibles=? WHERE id=?")) {
            ps.setInt(1, nuevoStock); ps.setLong(2, bookId); ps.executeUpdate();
        }
    }

    private Optional<Book> findOne(String sql, Object value) throws SQLException {
        List<Book> list = findMany(sql, value);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    private List<Book> findMany(String sql, Object value) throws SQLException {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (value != null) ps.setObject(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                List<Book> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    private Book map(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setId(rs.getLong("id")); b.setIsbn(rs.getString("isbn")); b.setTitulo(rs.getString("titulo")); b.setAutor(rs.getString("autor"));
        b.setCategoria(rs.getString("categoria")); b.setEjemplaresTotales(rs.getInt("ejemplares_totales")); b.setEjemplaresDisponibles(rs.getInt("ejemplares_disponibles"));
        b.setPrecioReferencia(rs.getDouble("precio_referencia")); b.setActivo(rs.getBoolean("is_activo")); b.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return b;
    }
}
