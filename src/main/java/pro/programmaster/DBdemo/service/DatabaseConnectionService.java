package pro.programmaster.DBdemo.service;

import pro.programmaster.DBdemo.config.DatabaseConfig;
import pro.programmaster.DBdemo.exception.DatabaseException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@Slf4j
@RequiredArgsConstructor
public class DatabaseConnectionService {
    private final DatabaseConfig databaseConfig;

    /**
     * Проверяет доступность базы данных
     */
    public boolean isDatabaseAvailable() {
        try (Connection connection = createConnection()) {
            return connection.isValid(3);
        } catch (SQLException e) {
            log.debug("Database check failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Создает соединение с пользовательской обработкой ошибок
     */
    public Connection createConnection() throws SQLException {
        try {
            return DriverManager.getConnection(
                    databaseConfig.getUrl(),
                    databaseConfig.getUsername(),
                    databaseConfig.getPassword()
            );
        } catch (SQLException e) {
            String friendlyMessage = getFriendlyErrorMessage(e);
            log.error("❌ Database connection error:\n {}", e);
            throw new DatabaseException(friendlyMessage, e);
        }
    }

    /**
     * Получает понятное сообщение об ошибке
     */
    private String getFriendlyErrorMessage(SQLException e) {
        String url = databaseConfig.getUrl();

        if (e.getMessage().contains("Connection refused")) {
            return String.format("Cannot connect to database at %s. Please ensure PostgreSQL is running.", extractHostFromUrl(url));
        } else if (e.getMessage().contains("password authentication failed")) {
            return "Authentication failed. Please check username and password in application.properties";
        } else if (e.getMessage().contains("database") && e.getMessage().contains("does not exist")) {
            return String.format("Database does not exist. Please create database: %s", extractDatabaseName(url));
        } else {
            return "Проблемы соединения с БД. Проверьте параметры подключения к БД в application.properties.";
        }
    }

    private String extractHostFromUrl(String url) {
        try {
            return url.replace("jdbc:postgresql://", "").split("/")[0];
        } catch (Exception e) {
            return url;
        }
    }

    private String extractDatabaseName(String url) {
        try {
            String[] parts = url.split("/");
            return parts[parts.length - 1];
        } catch (Exception e) {
            return "unknown";
        }
    }
}