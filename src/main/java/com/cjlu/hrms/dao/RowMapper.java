package com.cjlu.hrms.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

/** Turns one JDBC row into a domain object. */
@FunctionalInterface
public interface RowMapper<T> {

    T map(ResultSet resultSet) throws SQLException;
}