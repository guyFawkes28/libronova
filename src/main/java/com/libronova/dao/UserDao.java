package com.libronova.dao;

import com.libronova.model.User;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface UserDao {
    User create(User user) throws SQLException;
    User update(User user) throws SQLException;
    void deleteById(Long id) throws SQLException;
    java.util.Optional<User> findById(Long id) throws SQLException;
    Optional<User> findByUsername(String username) throws SQLException;
    List<User> findAll() throws SQLException;
}
