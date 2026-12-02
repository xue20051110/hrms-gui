package com.cjlu.hrms.dao.derby;

import com.cjlu.hrms.dao.AbstractDerbyDao;
import com.cjlu.hrms.dao.EmployeeDao;
import com.cjlu.hrms.dao.EmployeeFactory;
import com.cjlu.hrms.model.Employee;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Derby implementation of {@link EmployeeDao}. */
public class DerbyEmployeeDao extends AbstractDerbyDao implements EmployeeDao {

    private static final String COLUMNS = "id, employee_no, name, email, phone, department_id, "
            + "position, salary, hire_date, employee_type, bonus";

    public DerbyEmployeeDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public List<Employee> findAll() {
        return query("SELECT " + COLUMNS + " FROM employee ORDER BY employee_no",
                EmployeeFactory::fromRow);
    }

    @Override
    public Optional<Employee> findById(String id) {
        return queryOne("SELECT " + COLUMNS + " FROM employee WHERE id = ?",
                EmployeeFactory::fromRow, id);
    }

    @Override
    public Optional<Employee> findByEmployeeNo(String employeeNo) {
        return queryOne("SELECT " + COLUMNS + " FROM employee WHERE employee_no = ?",
                EmployeeFactory::fromRow, employeeNo);
    }

    @Override
    public List<Employee> search(String keyword, String departmentId) {
        StringBuilder sql = new StringBuilder("SELECT " + COLUMNS + " FROM employee WHERE 1 = 1");
        List<Object> parameters = new ArrayList<>();
        if (departmentId != null && !departmentId.isBlank()) {
            sql.append(" AND department_id = ?");
            parameters.add(departmentId.trim());
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (UPPER(name) LIKE ? OR UPPER(employee_no) LIKE ? OR UPPER(position) LIKE ?)");
            String pattern = "%" + keyword.trim().toUpperCase(Locale.ROOT) + "%";
            parameters.add(pattern);
            parameters.add(pattern);
            parameters.add(pattern);
        }
        sql.append(" ORDER BY employee_no");
        return query(sql.toString(), EmployeeFactory::fromRow, parameters.toArray());
    }

    @Override
    public List<Employee> findByDepartmentId(String departmentId) {
        return query("SELECT " + COLUMNS + " FROM employee WHERE department_id = ? ORDER BY employee_no",
                EmployeeFactory::fromRow, departmentId);
    }

    @Override
    public boolean existsByEmail(String email, String excludeId) {
        return queryInt("SELECT COUNT(*) FROM employee WHERE UPPER(email) = UPPER(?) AND id <> ?",
                email, excludeId == null ? "" : excludeId) > 0;
    }

    @Override
    public void insert(Employee employee) {
        execute("INSERT INTO employee (" + COLUMNS + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                employee.getId(),
                employee.getEmployeeNo(),
                employee.getName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getDepartmentId(),
                employee.getPosition(),
                BigDecimal.valueOf(employee.getSalary()),
                Date.valueOf(employee.getHireDate()),
                employee.isManager() ? "MANAGER" : "EMPLOYEE",
                BigDecimal.valueOf(employee.getBonus()));
    }

    @Override
    public void update(Employee employee) {
        execute("UPDATE employee SET name = ?, email = ?, phone = ?, department_id = ?, "
                        + "position = ?, salary = ?, hire_date = ?, employee_type = ?, bonus = ? "
                        + "WHERE id = ?",
                employee.getName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getDepartmentId(),
                employee.getPosition(),
                BigDecimal.valueOf(employee.getSalary()),
                Date.valueOf(employee.getHireDate()),
                employee.isManager() ? "MANAGER" : "EMPLOYEE",
                BigDecimal.valueOf(employee.getBonus()),
                employee.getId());
    }

    @Override
    public void delete(String id) {
        execute("DELETE FROM employee WHERE id = ?", id);
    }

    @Override
    public int count() {
        return queryInt("SELECT COUNT(*) FROM employee");
    }

    @Override
    public int countManagers() {
        return queryInt("SELECT COUNT(*) FROM employee WHERE employee_type = 'MANAGER'");
    }

    @Override
    public List<String> findAllIds() {
        return query("SELECT id FROM employee", resultSet -> resultSet.getString(1));
    }
}