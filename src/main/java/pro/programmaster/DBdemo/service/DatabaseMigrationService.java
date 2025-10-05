package pro.programmaster.DBdemo.service;

import pro.programmaster.DBdemo.config.DatabaseConfig;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DatabaseMigrationService {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseMigrationService.class);
    private final DatabaseConfig databaseConfig;

    public DatabaseMigrationService(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    public void migrate() {
        try {
            Flyway flyway = Flyway.configure()
                    .dataSource(databaseConfig.getUrl(), databaseConfig.getUsername(), databaseConfig.getPassword())
                    .locations("classpath:db/migration")
                    .baselineOnMigrate(true)
                    .load();

            flyway.migrate();
            logger.info("✅ Database migrations completed successfully");
        } catch (Exception e) {
            logger.error("❌ Database migration failed", e);
            throw new RuntimeException("Migration failed", e);
        }
    }
}