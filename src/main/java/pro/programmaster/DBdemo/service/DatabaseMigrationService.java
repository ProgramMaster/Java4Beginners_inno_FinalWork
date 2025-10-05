package pro.programmaster.DBdemo.service;

import pro.programmaster.DBdemo.config.DatabaseConfig;
import org.flywaydb.core.Flyway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class DatabaseMigrationService {
    private final DatabaseConfig databaseConfig;

    public void migrate() {
        try {
            Flyway flyway = Flyway.configure()
                    .dataSource(databaseConfig.getUrl(), databaseConfig.getUsername(), databaseConfig.getPassword())
                    .locations("classpath:db/migration")
                    .baselineOnMigrate(true)
                    .baselineVersion("0")
                    .cleanDisabled(false)
                    .load();

            // Показываем найденные миграции
            log.info("📋 Найдено миграций: {}", flyway.info().all().length);

            // Очищаем и пересоздаем все
            flyway.clean();
            flyway.migrate();

        } catch (Exception e) {
            log.error("❌ Ошибка миграции БД: {}", e.getMessage());
            log.debug("Детали:", e);
            throw new RuntimeException("Migration failed: " + e.getMessage(), e);
        }
    }

    /**
     * Очистка базы данных (для тестирования)
     */
    public void clean() {
        try {
            Flyway flyway = Flyway.configure()
                    .dataSource(databaseConfig.getUrl(), databaseConfig.getUsername(), databaseConfig.getPassword())
                    .load();

            flyway.clean();
            log.info("✅ База очищена");
        } catch (Exception e) {
            log.error("❌ Ошибка очистки базы: {}", e.getMessage());
        }
    }
}