package com.libronova.dao.jdbc;

import com.libronova.config.DBConnection;
import com.libronova.dao.MemberDao;
import com.libronova.model.Member;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcMemberDao implements MemberDao {
    private final DBConnection db;

    public JdbcMemberDao(DBConnection db) { this.db = db; }

    @Override
    public Member create(Member m) throws SQLException {
        String sql = "INSERT INTO socios(nombre,documento,email,telefono,estado,created_at) VALUES(?,?,?,?,?,?)";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getNombre());
            ps.setString(2, m.getDocumento());
            ps.setString(3, m.getEmail());
            ps.setString(4, m.getTelefono());
            ps.setString(5, m.getEstado());
            ps.setTimestamp(6, Timestamp.valueOf(m.getCreatedAt()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) m.setId(rs.getLong(1));
            }
            return m;
        }
    }

    @Override
    public List<Member> findAll() throws SQLException {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM socios ORDER BY id DESC"); ResultSet rs = ps.executeQuery()) {
            List<Member> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    @Override
    public Member update(Member m) throws SQLException {
        String sql = "UPDATE socios SET nombre=?,documento=?,email=?,telefono=?,estado=? WHERE id=?";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getNombre());
            ps.setString(2, m.getDocumento());
            ps.setString(3, m.getEmail());
            ps.setString(4, m.getTelefono());
            ps.setString(5, m.getEstado());
            ps.setLong(6, m.getId());
            ps.executeUpdate();
            return m;
        }
    }

    @Override
    public void deleteById(Long id) throws SQLException {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM socios WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<Member> findById(Long id) throws SQLException {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM socios WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(map(rs));
            }
        }
    }

    private Member map(ResultSet rs) throws SQLException {
        Member m = new Member();
        m.setId(rs.getLong("id"));
        m.setDocumento(rs.getString("documento"));
        m.setNombre(rs.getString("nombre"));
        m.setEmail(rs.getString("email"));
        m.setTelefono(rs.getString("telefono"));
        m.setEstado(rs.getString("estado"));
        m.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return m;
    }
}
