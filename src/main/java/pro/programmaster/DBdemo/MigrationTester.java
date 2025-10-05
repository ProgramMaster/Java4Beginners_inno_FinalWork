package pro.programmaster.DBdemo;

import org.flywaydb.core.api.output.MigrateResult;
import pro.programmaster.DBdemo.config.DatabaseConfig;
import pro.programmaster.DBdemo.config.PropertiesLoader;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.configuration.FluentConfiguration;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Отдельный класс для тестирования миграций Flyway
 * Не влияет на основной App.java
 */
@Slf4j
public class MigrationTester {

    public static void main(String[] args) {
        try {
            new MigrationTester().testMigrations();
        } catch (Exception e) {
            log.error("❌ Migration test failed", e);
        }
    }

    public void testMigrations() {
        log.info("🧪 Starting Migration Diagnostics...");

        try {
            // Загружаем конфигурацию
            PropertiesLoader propertiesLoader = new PropertiesLoader();
            DatabaseConfig databaseConfig = propertiesLoader.createDatabaseConfig();

            log.info("🔧 Database URL: {}", databaseConfig.getUrl());
            log.info("🔧 Database User: {}", databaseConfig.getUsername());

            // Шаг 1: Проверяем подключение к БД
            testDatabaseConnection(databaseConfig);

            // Шаг 2: Проверяем файлы миграции в classpath
            testMigrationFiles();

            // Шаг 3: Запускаем миграции с подробной диагностикой
            runMigrationWithDiagnostics(databaseConfig);

            // Шаг 4: Проверяем созданные таблицы
            verifyTables(databaseConfig);

            log.info("✅ Migration diagnostics completed successfully!");

        } catch (Exception e) {
            log.error("❌ Migration diagnostics failed: {}", e.getMessage());
        }
    }

    /**
     * Тестирование подключения к базе данных
     */
    private void testDatabaseConnection(DatabaseConfig databaseConfig) {
        log.info("\n📊 Step 1: Testing database connection...");

        try (Connection conn = DriverManager.getConnection(
                databaseConfig.getUrl(),
                databaseConfig.getUsername(),
                databaseConfig.getPassword())) {

            log.info("✅ Database connection successful");

            // Проверяем существующие таблицы
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                         "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'")) {

                log.info("📋 Existing tables in database:");
                boolean hasTables = false;
                while (rs.next()) {
                    log.info("   - {}", rs.getString("table_name"));
                    hasTables = true;
                }
                if (!hasTables) {
                    log.info("   (no tables found)");
                }
            }

        } catch (Exception e) {
            log.error("❌ Database connection failed: {}", e.getMessage());
            throw new RuntimeException("Database connection test failed", e);
        }
    }

    /**
     * Проверка наличия файлов миграции
     */
    private void testMigrationFiles() {
        log.info("\n📁 Step 2: Checking migration files...");

        String[] migrationFiles = {
                "db/migration/V1__Create_tables.sql",
                "db/migration/V2__Insert_test_data.sql"
        };

        ClassLoader classLoader = getClass().getClassLoader();
        boolean allFilesFound = true;

        for (String file : migrationFiles) {
            try (InputStream inputStream = classLoader.getResourceAsStream(file)) {
                if (inputStream != null) {
                    // Читаем первую строку для проверки содержимого
                    byte[] buffer = new byte[100];
                    int bytesRead = inputStream.read(buffer);
                    String firstLine = bytesRead > 0 ? new String(buffer, 0, bytesRead).split("\n")[0] : "empty";

                    log.info("✅ Found: {} -> {}", file, firstLine.trim());
                } else {
                    log.error("❌ NOT FOUND: {}", file);
                    allFilesFound = false;
                }
            } catch (Exception e) {
                log.error("❌ Error reading {}: {}", file, e.getMessage());
                allFilesFound = false;
            }
        }

        if (!allFilesFound) {
            // Диагностика classpath
            log.warn("🔍 Checking classpath structure...");
            checkClasspathStructure();
        }
    }

    /**
     * Диагностика структуры classpath
     */
    private void checkClasspathStructure() {
        try {
            ClassLoader classLoader = getClass().getClassLoader();

            // Проверяем различные возможные пути
            String[] possiblePaths = {
                    "db/migration",
                    "db/migration/",
                    "/db/migration",
                    "src/main/resources/db/migration"
            };

            for (String path : possiblePaths) {
                java.net.URL resource = classLoader.getResource(path);
                if (resource != null) {
                    log.info("📍 Resource found at: {} -> {}", path, resource);
                } else {
                    log.info("📍 Resource NOT found at: {}", path);
                }
            }

            // Проверяем корень resources
            java.net.URL rootResource = classLoader.getResource("");
            log.info("📦 Classpath root: {}", rootResource);

        } catch (Exception e) {
            log.debug("Classpath check error: {}", e.getMessage());
        }
    }

    /**
     * Запуск миграций с подробной диагностикой
     */
    private void runMigrationWithDiagnostics(DatabaseConfig databaseConfig) {
        log.info("\n🔄 Step 3: Running migrations with diagnostics...");

        try {
            FluentConfiguration flywayConfig = Flyway.configure()
                    .dataSource(databaseConfig.getUrl(), databaseConfig.getUsername(), databaseConfig.getPassword())
                    .locations("classpath:db/migration")
                    .encoding(StandardCharsets.UTF_8)
                    .baselineOnMigrate(true)
                    .baselineVersion("0")
                    .cleanDisabled(false)
                    .validateOnMigrate(true);

            Flyway flyway = flywayConfig.load();

            // Подробная диагностика конфигурации
            log.info("🔍 Flyway Configuration:");
            log.info("   - Locations: {}", String.join(", ", flywayConfig.getLocations()[0].getPath()));
            log.info("   - Baseline Version: {}", flywayConfig.getBaselineVersion());
            log.info("   - Baseline on Migrate: {}", flywayConfig.isBaselineOnMigrate());

            var info = flyway.info();
            log.info("📋 Migration Info:");
            log.info("   - Pending migrations: {}", info.pending().length);
            log.info("   - Applied migrations: {}", info.applied().length);
            log.info("   - All migrations: {}", info.all().length);

            if (info.all().length == 0) {
                log.error("🚨 CRITICAL: No migrations found by Flyway!");
                log.info("💡 Possible solutions:");
                log.info("   1. Check if files are in src/main/resources/db/migration/");
                log.info("   2. Run 'mvn clean compile' to rebuild");
                log.info("   3. Check file names: V1__Create_tables.sql, V2__Insert_test_data.sql");
                return;
            }

            // Показываем найденные миграции
            for (var migration : info.all()) {
                log.info("   - {}: {} ({})",
                        migration.getVersion(),
                        migration.getDescription(),
                        migration.getState());
            }

            // Запускаем миграцию
            log.info("🚀 Starting migration...");
            MigrateResult migrationsApplied = flyway.migrate();
            log.info("✅ Migrations applied: {}", migrationsApplied);

        } catch (Exception e) {
            log.error("❌ Migration failed: {}", e.getMessage());
            throw new RuntimeException("Migration test failed", e);
        }
    }

    /**
     * Проверка созданных таблиц
     */
    private void verifyTables(DatabaseConfig databaseConfig) {
        log.info("\n✅ Step 4: Verifying created tables...");

        String[] expectedTables = {"product", "customer", "orders", "order_status"};

        try (Connection conn = DriverManager.getConnection(
                databaseConfig.getUrl(),
                databaseConfig.getUsername(),
                databaseConfig.getPassword());
             Statement stmt = conn.createStatement()) {

            for (String table : expectedTables) {
                try {
                    stmt.executeQuery("SELECT COUNT(*) FROM " + table);
                    log.info("✅ Table '{}' exists and accessible", table);

                    // Проверяем количество записей
                    ResultSet countRs = stmt.executeQuery("SELECT COUNT(*) as cnt FROM " + table);
                    if (countRs.next()) {
                        log.info("   - Records: {}", countRs.getInt("cnt"));
                    }

                } catch (Exception e) {
                    log.error("❌ Table '{}' missing or inaccessible: {}", table, e.getMessage());
                }
            }

        } catch (Exception e) {
            log.error("❌ Table verification failed: {}", e.getMessage());
        }
    }
}