package coursework.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;

import coursework.db.ConnectionManager;
import coursework.exception.DataAccessException;
import coursework.model.Employee;

public class EmployeeDao {
    private static final String SELECT_BASE =
            "SELECT e.empno, e.ename, e.job, e.mgr, e.hiredate, e.sal, e.comm, e.deptno, "
            + "m.ename AS manager_name, d.dname AS department_name "
            + "FROM emp e "
            + "LEFT JOIN emp m ON m.empno = e.mgr "
            + "LEFT JOIN dept d ON d.deptno = e.deptno ";
    private static final String SELECT_ALL = SELECT_BASE + "ORDER BY e.empno";
    private static final String SELECT_BY_DEPARTMENT =
            SELECT_BASE + "WHERE e.deptno = ? ORDER BY e.ename";
    private static final String EXISTS = "SELECT 1 FROM emp WHERE empno = ?";
    private static final String NEXT_NUMBER = "SELECT COALESCE(MAX(empno), 0) + 1 FROM emp";
    private static final String COUNT_BY_DEPARTMENT = "SELECT COUNT(*) FROM emp WHERE deptno = ?";
    private static final String COUNT_SUBORDINATES = "SELECT COUNT(*) FROM emp WHERE mgr = ?";
    private static final String INSERT =
            "INSERT INTO emp (empno, ename, job, mgr, hiredate, sal, comm, deptno) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE emp SET ename = ?, job = ?, mgr = ?, hiredate = ?, sal = ?, comm = ?, "
            + "deptno = ? WHERE empno = ?";
    private static final String DELETE = "DELETE FROM emp WHERE empno = ?";

    private final ConnectionManager connectionManager;

    public EmployeeDao(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    public ArrayList<Employee> findAll() {
        Connection connection = connectionManager.getConnection();

        try (PreparedStatement statement = connection.prepareStatement(SELECT_ALL)) {
            return readList(statement);
        } catch (SQLException e) {
            throw new DataAccessException("Помилка читання працівників: " + e.getMessage(), e);
        }
    }

    public ArrayList<Employee> findByDepartment(int departmentNumber) {
        Connection connection = connectionManager.getConnection();

        try (PreparedStatement statement = connection.prepareStatement(SELECT_BY_DEPARTMENT)) {
            statement.setInt(1, departmentNumber);
            return readList(statement);
        } catch (SQLException e) {
            throw new DataAccessException("Помилка читання працівників: " + e.getMessage(), e);
        }
    }

    public boolean exists(int number) {
        Connection connection = connectionManager.getConnection();

        try (PreparedStatement statement = connection.prepareStatement(EXISTS)) {
            statement.setInt(1, number);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Помилка перевірки працівника: " + e.getMessage(), e);
        }
    }

    public int nextNumber() {
        return queryInt(NEXT_NUMBER, null);
    }

    public int countByDepartment(int departmentNumber) {
        return queryInt(COUNT_BY_DEPARTMENT, Integer.valueOf(departmentNumber));
    }

    public int countSubordinates(int managerNumber) {
        return queryInt(COUNT_SUBORDINATES, Integer.valueOf(managerNumber));
    }

    public void insert(Employee employee) {
        Connection connection = connectionManager.getConnection();

        try (PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setInt(1, employee.getNumber());
            fillFields(statement, employee, 2);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Помилка додавання працівника: " + e.getMessage(), e);
        }
    }

    public int update(Employee employee) {
        Connection connection = connectionManager.getConnection();

        try (PreparedStatement statement = connection.prepareStatement(UPDATE)) {
            fillFields(statement, employee, 1);
            statement.setInt(8, employee.getNumber());
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Помилка оновлення працівника: " + e.getMessage(), e);
        }
    }

    public int delete(int number) {
        Connection connection = connectionManager.getConnection();

        try (PreparedStatement statement = connection.prepareStatement(DELETE)) {
            statement.setInt(1, number);
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Помилка видалення працівника: " + e.getMessage(), e);
        }
    }

    private int queryInt(String sql, Integer parameter) {
        Connection connection = connectionManager.getConnection();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            if (parameter != null) {
                statement.setInt(1, parameter.intValue());
            }
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Помилка запиту до бази даних: " + e.getMessage(), e);
        }
    }

    private static ArrayList<Employee> readList(PreparedStatement statement) throws SQLException {
        ArrayList<Employee> result = new ArrayList<>();

        try (ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.add(map(rs));
            }
        }
        return result;
    }

    private static Employee map(ResultSet rs) throws SQLException {
        Date hireDate = rs.getDate("hiredate");

        Employee employee = Employee.fromDatabase(
                rs.getInt("empno"),
                rs.getString("ename"),
                rs.getString("job"),
                readInteger(rs, "mgr"),
                hireDate == null ? null : hireDate.toLocalDate(),
                rs.getBigDecimal("sal"),
                rs.getBigDecimal("comm"),
                readInteger(rs, "deptno"));
        employee.setManagerName(rs.getString("manager_name"));
        employee.setDepartmentName(rs.getString("department_name"));
        return employee;
    }

    private static Integer readInteger(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : Integer.valueOf(value);
    }

    private static void fillFields(PreparedStatement statement, Employee employee, int start)
            throws SQLException {
        statement.setString(start, employee.getName());
        statement.setString(start + 1, employee.getJob());
        if (employee.getManagerNumber() == null) {
            statement.setNull(start + 2, Types.NUMERIC);
        } else {
            statement.setInt(start + 2, employee.getManagerNumber().intValue());
        }
        statement.setDate(start + 3, Date.valueOf(employee.getHireDate()));
        statement.setBigDecimal(start + 4, employee.getSalary());
        if (employee.getCommission() == null) {
            statement.setNull(start + 5, Types.NUMERIC);
        } else {
            statement.setBigDecimal(start + 5, employee.getCommission());
        }
        statement.setInt(start + 6, employee.getDepartmentNumber().intValue());
    }
}
