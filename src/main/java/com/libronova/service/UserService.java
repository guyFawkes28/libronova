package com.libronova.service;

import com.libronova.model.User;

import java.sql.SQLException;
import java.util.List;

public interface UserService {
    User create(User user) throws SQLException;
    User update(User user) throws SQLException;
    void delete(Long id) throws SQLException;
    User login(String username, String password) throws SQLException;
    List<User> list() throws SQLException;
}
