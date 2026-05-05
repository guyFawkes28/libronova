package com.libronova.dao.jdbc;

import com.libronova.config.DBConnection;
import com.libronova.dao.UserDao;
import com.libronova.model.Role;
import com.libronova.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcUserDao implements UserDao {
    private final DBConnection db;

    public JdbcUserDao(DBConnection db) { this.db = db; }

    @Override
    public User create(User user) throws SQLException {
        String sql = "INSERT INTO usuarios(username,password,role,estado,created_at) VALUES(?,?,?,?,?)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername()); ps.setString(2, user.getPassword()); ps.setString(3, user.getRole().name());
            ps.setString(4, user.getEstado()); ps.setTimestamp(5, Timestamp.valueOf(user.getCreatedAt())); ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) user.setId(rs.getLong(1)); }
            return user;
        }
    }

    @Override
    public User update(User user) throws SQLException {
        String sql = "UPDATE usuarios SET username=?,password=?,role=?,estado=? WHERE id=?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getRole().name());
            ps.setString(4, user.getEstado());
            ps.setLong(5, user.getId());
            ps.executeUpdate();
            return user;
        }
    }

    @Override
    public void deleteById(Long id) throws SQLException {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM usuarios WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<User> findById(Long id) throws SQLException {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM usuarios WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public Optional<User> findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE username=?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<User> findAll() throws SQLException {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM usuarios"); ResultSet rs = ps.executeQuery()) {
            List<User> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id")); u.setUsername(rs.getString("username")); u.setPassword(rs.getString("password"));
        u.setRole(Role.valueOf(rs.getString("role"))); u.setEstado(rs.getString("estado")); u.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return u;
    }
}
