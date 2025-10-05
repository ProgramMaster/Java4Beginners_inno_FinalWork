package pro.programmaster.DBdemo.dao;

import lombok.RequiredArgsConstructor;
import pro.programmaster.DBdemo.config.DatabaseConfig;
import pro.programmaster.DBdemo.exception.DatabaseException;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Упрощенная реализация JdbcTemplate для работы с БД
 */
@Slf4j
@RequiredArgsConstructor
public class JdbcTemplate {
    private final DatabaseConfig databaseConfig;

    /**
     * Выполняет SQL запрос и возвращает сгенерированный ID
     */
    public Integer executeInsert(String sql, Object... params) {
        log.debug("Executing INSERT: {}", sql);
        return execute(sql, statement -> {
            try {
                statement.executeUpdate();
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    return generatedKeys.next() ? generatedKeys.getInt(1) : null;
                }
            } catch (SQLException e) {
                throw new DatabaseException("Error executing INSERT", e);
            }
        }, params);
    }

    /**
     * Выполняет SQL запрос и возвращает одну запись
     */
    public <T> T queryForObject(String sql, ResultSetMapper<T> mapper, Object... params) {
        log.debug("Executing QUERY: {}", sql);
        List<T> results = query(sql, mapper, params);
        return results.isEmpty() ? null : results.get(0);
    }

    /**
     * Выполняет SQL запрос и возвращает список записей
     */
    public <T> List<T> query(String sql, ResultSetMapper<T> mapper, Object... params) {
        return execute(sql, statement -> {
            List<T> results = new ArrayList<>();
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    results.add(mapper.map(rs));
                }
            } catch (SQLException e) {
                throw new DatabaseException("Error mapping ResultSet", e);
            }
            return results;
        }, params);
    }


    /**
     * Выполняет SQL запрос на обновление
     */
    public int executeUpdate(String sql, Object... params) {
        log.debug("Executing UPDATE: {}", sql);
        return execute(sql, statement -> {
            try {
                return statement.executeUpdate();
            } catch (SQLException e) {
                throw new DatabaseException("Error executing UPDATE", e);
            }
        }, params);
    }

    /**
     * Общий метод выполнения SQL операций
     */
    private <T> T execute(String sql, Function<PreparedStatement, T> action, Object... params) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            setParameters(statement, params);
            return action.apply(statement);

        } catch (SQLException e) {
            log.error("SQL error executing: {}", sql, e);
            throw new DatabaseException("Error executing SQL: " + sql, e);
        }
    }

    /**
     * Установка параметров в PreparedStatement
     */
    private void setParameters(PreparedStatement statement, Object[] params) throws SQLException {
        if (params != null) {
            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }
        }
    }

    /**
     * Получение соединения с БД
     */
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                databaseConfig.getUrl(),
                databaseConfig.getUsername(),
                databaseConfig.getPassword()
        );
    }

    /**
     * Функциональный интерфейс для маппинга ResultSet.
     * Может бросать SQLException, которое будет преобразовано в DatabaseException
     */
    @FunctionalInterface
    public interface ResultSetMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }
}