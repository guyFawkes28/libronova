package com.libronova.service;

import com.libronova.model.Role;
import com.libronova.model.User;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class UserCreateDefaultsDecorator implements UserService {
    private final UserService delegate;

    public UserCreateDefaultsDecorator(UserService delegate) {
        this.delegate = delegate;
    }

    @Override
    public User create(User user) throws SQLException {
        if (user.getRole() == null) user.setRole(Role.ASISTENTE);
        if (user.getEstado() == null) user.setEstado("ACTIVO");
        if (user.getCreatedAt() == null) user.setCreatedAt(LocalDateTime.now());
        return delegate.create(user);
    }

    @Override
    public User update(User user) throws SQLException {
        return delegate.update(user);
    }

    @Override
    public void delete(Long id) throws SQLException {
        delegate.delete(id);
    }

    @Override
    public User login(String username, String password) throws SQLException {
        return delegate.login(username, password);
    }

    @Override
    public List<User> list() throws SQLException {
        return delegate.list();
    }
}
