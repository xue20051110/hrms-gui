package com.cjlu.hrms.service;

import com.cjlu.hrms.dao.UserDao;
import com.cjlu.hrms.model.User;
import com.cjlu.hrms.util.Passwords;

import java.util.Optional;

/** Checks credentials against the salted hashes in APP_USER. */
public class AuthService {

    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    public Optional<User> authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return Optional.empty();
        }
        return userDao.findByUsername(username.trim())
                .filter(user -> Passwords.matches(password, user.getSalt(), user.getPasswordHash()));
    }
}