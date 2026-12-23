package coursework.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;

import coursework.db.ConnectionManager;
import coursework.exception.DataAccessException;
import coursework.model.Department;
import coursework.model.DepartmentSort;
import coursework.model.DepartmentSummary;

public class DepartmentDao {
    private static final String SELECT_ALL =
            "SELECT deptno, dname, loc FROM dept ORDER BY deptno";
    private static final String SELECT_SUMMARY =
            "SELECT d.deptno, d.dname, d.loc, COUNT(e.empno) AS employee_count "
            + "FROM dept d LEFT JOIN emp e ON e.deptno = d.deptno "
            + "GROUP BY d.deptno, d.dname, d.loc ORDER BY ";
    private static final String EXISTS = "SELECT 1 FROM dept WHERE deptno = ?";
    private static final String NEXT_NUMBER =
            "SELECT COALESCE(MAX(deptno), 0) + 10 FROM dept";
    private static final String INSERT =
            "INSERT INTO dept (deptno, dname, loc) VALUES (?, ?, ?)";
    private static final String UPDATE =
            "UPDATE dept SET dname = ?, loc = ? WHERE deptno = ?";
    private static final String DELETE = "DELETE FROM dept WHERE deptno = ?";

    private final ConnectionManager connectionManager;

    public DepartmentDao(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    public ArrayList<Department> findAll() {
        ArrayList<Department> result = new ArrayList<>();
        Connection connection = connectionManager.getConnection();

        try (PreparedStatement statement = connection.prepareStatement(SELECT_ALL);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Помилка читання підрозділів: " + e.getMessage(), e);
        }
        return result;
    }

    public ArrayList<DepartmentSummary> findSummaries(DepartmentSort sort) {
        ArrayList<DepartmentSummary> result = new ArrayList<>();
        Connection connection = connectionManager.getConnection();

        try (PreparedStatement statement = connection.prepareStatement(
                SELECT_SUMMARY + sort.getOrderBy());
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.add(new DepartmentSummary(map(rs), rs.getInt("employee_count")));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Помилка читання підрозділів: " + e.getMessage(), e);
        }
        return result;
    }

    public boolean exists(int number) {
        Connection connection = connectionManager.getConnection();

        try (PreparedStatement statement = connection.prepareStatement(EXISTS)) {
            statement.setInt(1, number);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Помилка перевірки підрозділу: " + e.getMessage(), e);
        }
    }

    public int nextNumber() {
        Connection connection = connectionManager.getConnection();

        try (PreparedStatement statement = connection.prepareStatement(NEXT_NUMBER);
             ResultSet rs = statement.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new DataAccessException("Помилка отримання номера: " + e.getMessage(), e);
        }
    }

    public void insert(Department department) {
        Connection connection = connectionManager.getConnection();

        try (PreparedStatement statement = connection.prepareStatement(INSERT)) {
            statement.setInt(1, department.getNumber());
            statement.setString(2, department.getName());
            setNullableString(statement, 3, department.getLocation());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Помилка додавання підрозділу: " + e.getMessage(), e);
        }
    }

    public int update(Department department) {
        Connection connection = connectionManager.getConnection();

        try (PreparedStatement statement = connection.prepareStatement(UPDATE)) {
            statement.setString(1, department.getName());
            setNullableString(statement, 2, department.getLocation());
            statement.setInt(3, department.getNumber());
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Помилка оновлення підрозділу: " + e.getMessage(), e);
        }
    }

    public int delete(int number) {
        Connection connection = connectionManager.getConnection();

        try (PreparedStatement statement = connection.prepareStatement(DELETE)) {
            statement.setInt(1, number);
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Помилка видалення підрозділу: " + e.getMessage(), e);
        }
    }

    private static Department map(ResultSet rs) throws SQLException {
        return Department.fromDatabase(rs.getInt("deptno"), rs.getString("dname"), rs.getString("loc"));
    }

    private static void setNullableString(PreparedStatement statement, int index, String value)
            throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.VARCHAR);
        } else {
            statement.setString(index, value);
        }
    }
}
