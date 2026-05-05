package com.libronova.service;

import com.libronova.dao.UserDao;
import com.libronova.exception.BusinessException;
import com.libronova.exception.NotFoundException;
import com.libronova.model.User;

import java.sql.SQLException;
import java.util.List;

public class UserServiceImpl implements UserService {
    private final UserDao userDao;

    public UserServiceImpl(UserDao userDao) { this.userDao = userDao; }

    @Override
    public User create(User user) throws SQLException {
        if (userDao.findByUsername(user.getUsername()).isPresent()) throw new BusinessException("Username ya existe");
        return userDao.create(user);
    }

    @Override
    public User update(User user) throws SQLException {
        User current = userDao.findById(user.getId()).orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
        if (!current.getUsername().equals(user.getUsername()) && userDao.findByUsername(user.getUsername()).isPresent()) {
            throw new BusinessException("Username ya existe");
        }
        return userDao.update(user);
    }

    @Override
    public void delete(Long id) throws SQLException {
        userDao.findById(id).orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
        userDao.deleteById(id);
    }

    @Override
    public User login(String username, String password) throws SQLException {
        User user = userDao.findByUsername(username).orElseThrow(() -> new NotFoundException("Usuario no encontrado"));
        if (!user.getPassword().equals(password)) throw new BusinessException("Credenciales inválidas");
        return user;
    }

    @Override
    public List<User> list() throws SQLException {
        return userDao.findAll();
    }
}
