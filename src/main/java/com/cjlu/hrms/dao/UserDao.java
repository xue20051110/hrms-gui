package com.cjlu.hrms.dao;

import com.cjlu.hrms.model.User;

import java.util.Optional;

/** Data-access contract for application accounts. */
public interface UserDao {

    Optional<User> findByUsername(String username);

    void insert(User user);

    int count();
}