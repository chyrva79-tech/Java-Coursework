package coursework.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import coursework.exception.DataAccessException;

public class ConnectionManager {
    private static final int LOGIN_TIMEOUT_SECONDS = 10;

    private Connection connection;
    private String user;
    private String database;

    public void connect(String host, int port, String database, String user, String password) {
        String url = "jdbc:postgresql://" + host + ":" + port + "/" + database;

        try {
            DriverManager.setLoginTimeout(LOGIN_TIMEOUT_SECONDS);
            connection = DriverManager.getConnection(url, user, password);
            this.user = user;
            this.database = database;
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося підключитися до бази даних: "
                    + e.getMessage(), e);
        }
    }

    public Connection getConnection() {
        if (connection == null) {
            throw new DataAccessException("Немає підключення до бази даних");
        }
        return connection;
    }

    public String getUser() {
        return user;
    }

    public String getDatabase() {
        return database;
    }

    public void close() {
        if (connection == null) {
            return;
        }

        try {
            connection.close();
        } catch (SQLException e) {
            System.out.println("Помилка закриття з'єднання: " + e.getMessage());
        }
        connection = null;
    }
}
