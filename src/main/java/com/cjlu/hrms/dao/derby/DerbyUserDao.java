package com.cjlu.hrms.dao.derby;

import com.cjlu.hrms.dao.AbstractDerbyDao;
import com.cjlu.hrms.dao.UserDao;
import com.cjlu.hrms.model.User;

import javax.sql.DataSource;
import java.util.Optional;

/** Derby implementation of {@link UserDao}. */
public class DerbyUserDao extends AbstractDerbyDao implements UserDao {

    public DerbyUserDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return queryOne("SELECT username, display_name, role, salt, password_hash "
                        + "FROM app_user WHERE UPPER(username) = UPPER(?)",
                resultSet -> new User(
                        resultSet.getString("username"),
                        resultSet.getString("display_name"),
                        resultSet.getString("role"),
                        resultSet.getString("salt"),
                        resultSet.getString("password_hash")),
                username);
    }

    @Override
    public void insert(User user) {
        execute("INSERT INTO app_user (username, display_name, role, salt, password_hash) "
                        + "VALUES (?, ?, ?, ?, ?)",
                user.getUsername(), user.getDisplayName(), user.getRole(),
                user.getSalt(), user.getPasswordHash());
    }

    @Override
    public int count() {
        return queryInt("SELECT COUNT(*) FROM app_user");
    }
}