package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    private static DBConnection instance;
    private final String url;
    private final String username;
    private final String password;

    private DBConnection() {
        Properties properties = new Properties();
        try (FileInputStream input = new FileInputStream("db.properties")) {
            properties.load(input);
        } catch (IOException e) {
            System.out.println("Error reading db.properties: " + e.getMessage());
        }

        this.url = properties.getProperty("db.url", "jdbc:mysql://localhost:3306/expense_tracker");
        this.username = properties.getProperty("db.username", "root");
        this.password = properties.getProperty("db.password", "");
    }

    public static synchronized DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}
