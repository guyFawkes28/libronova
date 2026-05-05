package com.libronova.controller;

import com.libronova.model.User;
import com.libronova.service.UserService;
import com.libronova.util.AppLogger;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

public class UserController {
    private static final Logger LOG = AppLogger.get();
    private final UserService service;

    public UserController(UserService service) { this.service = service; }

    public User login(String username, String password) throws SQLException {
        LOG.info("HTTP POST /auth/login");
        return service.login(username, password);
    }

    public User create(User user) throws SQLException {
        LOG.info("HTTP POST /users");
        return service.create(user);
    }

    public User update(User user) throws SQLException {
        LOG.info("HTTP PATCH /users/" + user.getId());
        return service.update(user);
    }

    public void delete(Long id) throws SQLException {
        LOG.info("HTTP DELETE /users/" + id);
        service.delete(id);
    }

    public List<User> list() throws SQLException {
        LOG.info("HTTP GET /users");
        return service.list();
    }
}
