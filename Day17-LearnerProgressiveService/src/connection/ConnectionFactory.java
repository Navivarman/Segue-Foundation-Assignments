package connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {

    private final String url;
    private final String username;
    private final String password;

    public ConnectionFactory() {
        this.url = System.getenv("DB_URL");
        this.username = System.getenv("DB_USER");
        this.password = System.getenv("DB_PASSWORD");

        if (url == null || username == null || password == null) {
            throw new IllegalStateException(
                    "Database configuration is missing."
            );
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                url, username, password
        );
    }
}