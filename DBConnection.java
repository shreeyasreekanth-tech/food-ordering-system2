package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Central JDBC connection class for the MySQL backend.
 */
public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/food_ordering_system?useSSL=false&serverTimezone=UTC";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "root";

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("MySQL JDBC Driver not found. Add mysql-connector-j to the classpath.", ex);
        }
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
