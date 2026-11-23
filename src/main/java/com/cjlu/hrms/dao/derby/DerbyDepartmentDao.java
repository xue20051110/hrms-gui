package com.cjlu.hrms.dao.derby;

import com.cjlu.hrms.dao.AbstractDerbyDao;
import com.cjlu.hrms.dao.DepartmentDao;
import com.cjlu.hrms.model.Department;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Derby implementation of {@link DepartmentDao}. All SQL for departments lives here. */
public class DerbyDepartmentDao extends AbstractDerbyDao implements DepartmentDao {

    private static final String COLUMNS = "id, name, location, description";

    public DerbyDepartmentDao(DataSource dataSource) {
        super(dataSource);
    }

    private static Department map(ResultSet resultSet) throws SQLException {
        return new Department(
                resultSet.getString("id"),
                resultSet.getString("name"),
                resultSet.getString("location"),
                resultSet.getString("description"));
    }

    @Override
    public List<Department> findAll() {
        return query("SELECT " + COLUMNS + " FROM department ORDER BY id", DerbyDepartmentDao::map);
    }

    @Override
    public Optional<Department> findById(String id) {
        return queryOne("SELECT " + COLUMNS + " FROM department WHERE id = ?",
                DerbyDepartmentDao::map, id);
    }

    @Override
    public Optional<Department> findByName(String name) {
        return queryOne("SELECT " + COLUMNS + " FROM department WHERE UPPER(name) = UPPER(?)",
                DerbyDepartmentDao::map, name);
    }

    @Override
    public boolean existsByName(String name, String excludeId) {
        int count = queryInt(
                "SELECT COUNT(*) FROM department WHERE UPPER(name) = UPPER(?) AND id <> ?",
                name, excludeId == null ? "" : excludeId);
        return count > 0;
    }

    @Override
    public void insert(Department department) {
        execute("INSERT INTO department (" + COLUMNS + ") VALUES (?, ?, ?, ?)",
                department.getId(), department.getName(),
                department.getLocation(), department.getDescription());
    }

    @Override
    public void update(Department department) {
        execute("UPDATE department SET name = ?, location = ?, description = ? WHERE id = ?",
                department.getName(), department.getLocation(),
                department.getDescription(), department.getId());
    }

    @Override
    public void delete(String id) {
        execute("DELETE FROM department WHERE id = ?", id);
    }

    @Override
    public int count() {
        return queryInt("SELECT COUNT(*) FROM department");
    }

    @Override
    public Map<String, Integer> headcountByDepartment() {
        Map<String, Integer> result = new LinkedHashMap<>();
        List<Map.Entry<String, Integer>> rows = query(
                "SELECT department_id, COUNT(*) AS staff FROM employee GROUP BY department_id",
                resultSet -> Map.entry(resultSet.getString("department_id"), resultSet.getInt("staff")));
        for (Map.Entry<String, Integer> row : rows) {
            result.put(row.getKey(), row.getValue());
        }
        return result;
    }
}