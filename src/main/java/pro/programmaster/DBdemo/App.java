package pro.programmaster.DBdemo;

import pro.programmaster.DBdemo.config.*;
import pro.programmaster.DBdemo.dao.*;
import pro.programmaster.DBdemo.model.*;
import pro.programmaster.DBdemo.service.*;

import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;


/**
 * Главный класс приложения - точка входа
 * @Slf4j для логирования вместо System.out.println
 */
@Slf4j
public class App {
    static {
        // Глобальная обработка необработанных исключений
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            if (throwable.getCause() instanceof java.sql.SQLException) {
                System.err.println("❌ Ошибка БД: " + getFriendlyMessage(throwable.getCause()));
            } else {
                System.err.println("❌ Неизвестная ошибка: " + throwable.getMessage());
            }
        });
    }

    private static String getFriendlyMessage(Throwable throwable) {
        if (throwable.getMessage().contains("Connection refused")) {
            return "Cannot connect to database. Please ensure PostgreSQL is running.";
        }
        return "Database operation failed. Please check configuration.";
    }

    /**
     * Стартовый метод приложения
     * @param args
     */
    public static void main(String[] args) {
        try {
            new App().run();
        } catch (Exception e) {
            log.error("❌ Ошибка приложения", e);
        }
    }

    public void run() {
        try {
            // Отключаем логи Flyway
            System.setProperty("flyway.loggers", "slf4j");
            java.util.logging.Logger.getLogger("org.flywaydb").setLevel(Level.ALL);

            log.info(" Запуск Демо-приложения работающего с базой данных ...");

            // Инициализация конфигурации
            PropertiesLoader propertiesLoader = new PropertiesLoader();
            DatabaseConfig databaseConfig = propertiesLoader.createDatabaseConfig();

            // Проверка соединения перед запуском
            DatabaseConnectionService connectionService = new DatabaseConnectionService(databaseConfig);
            if (!connectionService.isDatabaseAvailable()) {
                log.error("❌ БД не доступна! DB URL: {}", databaseConfig.getUrl());
                return;
            }

            log.info("✅ Успешное подключение к БД");

            // Запуск миграций БД
            DatabaseMigrationService migrationService = new DatabaseMigrationService(databaseConfig);

            // Запуск миграций БД
            log.info("🔄 Запуск миграции БД ...");
//            migrationService.clean();
            migrationService.migrate();
            log.info("✅ Миграция завершена");

            // Проверка существования таблиц
            checkTablesExist(databaseConfig);

            // Инициализация репозиториев и сервиса
            EcommerceService ecommerceService = createEcommerceService(databaseConfig);

            // Демонстрация работы приложения
            demonstrateApplication(ecommerceService);

            log.info("✅ Приложение отработало успешно!");

        } catch (Exception e) {
            log.error("❌ Возникли проблемы в работе приложения: {}", e.getMessage());
            // throw new RuntimeException("Возникли проблемы в работе приложения", e);

            // Не логируем stack trace для пользовательских ошибок
            if (!(e.getCause() instanceof java.sql.SQLException)) {
                log.debug("Debug info:", e);
            }
        }
    }



    /**
     * Проверка существования таблиц после миграции
     */
    private void checkTablesExist(DatabaseConfig databaseConfig) {
        try (Connection conn = DriverManager.getConnection(
                databaseConfig.getUrl(),
                databaseConfig.getUsername(),
                databaseConfig.getPassword());
             Statement stmt = conn.createStatement()) {

            String[] tables = {"product", "customer", "orders", "order_status"};

            for (String table : tables) {
                try {
                    stmt.executeQuery("SELECT 1 FROM " + table + " LIMIT 1");
                    log.info("✅ Таблица '{}' существует", table);
                } catch (SQLException e) {
                    log.error("❌ Таблица '{}' не существует или пустая", table);
                }
            }

        } catch (SQLException e) {
            log.error("❌ Ошибка проверки таблиц: {}", e.getMessage());
        }
    }

    /**
     * Создание сервиса с зависимостями
     */
    private EcommerceService createEcommerceService(DatabaseConfig databaseConfig) {
        // Создаем JdbcTemplate
        JdbcTemplate jdbcTemplate = new JdbcTemplate(databaseConfig);

        // Создаем репозитории, передавая JdbcTemplate
        ProductRepository productRepository = new ProductRepository(jdbcTemplate);
        CustomerRepository customerRepository = new CustomerRepository(jdbcTemplate);
        OrderRepository orderRepository = new OrderRepository(jdbcTemplate);

        // Создаем сервис, передавая репозитории
        return new EcommerceService(productRepository, customerRepository, orderRepository);
    }

    /**
     * Демонстрация основных возможностей приложения
     */
    private void demonstrateApplication(EcommerceService service) {
        log.info("\n? Демонстрация возможностей приложения ...");

        demonstrateCreateOperations(service);  // Создание данных
        demonstrateOrderOperations(service);   // Работа с заказами
        demonstrateReadOperations(service);    // Чтение данных
        demonstrateUpdateOperations(service);  // Обновление данных
        demonstrateDeleteTestOrders(service);  // Удаление тестовых данных
        demonstrateFinalState(service);        // Финальное состояние
    }

    /**
     * Демонстрация основных возможностей приложения. Создание товара и клиента
     */
    private void demonstrateCreateOperations(EcommerceService service) {
        log.info("\n? 1. Создание нового товара и клиента ...");

        Product product = service.createProduct(
                "Игровая консоль Nintendo Switch",
                new BigDecimal("29999.00"),
                25,
                "Электроника"
        );
        log.info("📦 Создан продукт: {}", product);

        // Создаем только нового уникального клиента
        String timestamp = String.valueOf(System.currentTimeMillis());
        String uniquePhone = "+7912" + timestamp.substring(7);
        String uniqueEmail = "new_customer_" + timestamp.substring(7) + "@mail.ru";

        Customer customer = service.createCustomer(
                "Новый",
                "Клиент",
                uniquePhone,
                uniqueEmail
        );
        log.info("✅ Создан клиент: {}", customer);
    }

    /**
     * Демонстрация основных возможностей приложения. Создание заказа
     */
    private void demonstrateOrderOperations(EcommerceService service) {
        log.info("\n📦 2. Создание заказа ...");

        Order order = service.createOrder(1, 1, 3);
        log.info("✅ Создан заказ: {}", order);
    }

    /**
     * Демонстрация основных возможностей приложения. Чтение 5 последних заказазов
     */
    private void demonstrateReadOperations(EcommerceService service) {
        log.info("\n? 3. Чтение 5 последних заказов...");

        List<Order> orders = service.getLastOrders(5);
        printOrdersTable(orders);
    }

    /**
     * Демонстрация основных возможностей приложения. Обновление товара
     */
    private void demonstrateUpdateOperations(EcommerceService service) {
        log.info("\n📦 4. Обновление товара...");

        Product updated = service.updateProductPriceAndQuantity(
                1,
                new BigDecimal("84999.00"),
                10
        );
        log.info("✅ Обновление товара завершено : {}", updated);
    }

    /**
     * Демонстрация основных возможностей приложения. Удаление заказов
     */
    private void demonstrateDeleteTestOrders(EcommerceService service) {
        log.info("\n📦 5. Удаление заказов ...");

        Order order = service.deleteTestRecords();
        log.info("✅ Удаление заказов завершено ");
    }

    /**
     * Демонстрация основных возможностей приложения. Формирование и вывод итогов
     */
    private void demonstrateFinalState(EcommerceService service) {
        log.info("\n📊 Финальная стадия. Итоги:");

        List<Product> products = service.getAllProducts();
        log.info("📊 Всего товаров: {}", products.size());

        List<Customer> customers = service.getAllCustomers();
        log.info("📊 Всего покупателей: {}", customers.size());

        List<Order> orders = service.getLastOrders(3);
        log.info("📊 Последние заказы: {}", orders.size());
    }

    /**
     * Красивый вывод таблицы заказов в консоли
     */
    private void printOrdersTable(List<Order> orders) {
        if (orders.isEmpty()) {
            log.info("Заказы не найдены");
            return;
        }

        // Вывод заголовка таблицы
        log.info("┌─────┬──────────────────┬────────────────────────────┬────────┬─────────────────────┬───────────────┬────────────┐");
        log.info("│ ID  │ Клиент           │ Товар                      │ Кол-во │ Дата заказа         │ Статус        │ Сумма      │");
        log.info("├─────┼──────────────────┼────────────────────────────┼────────┼─────────────────────┼───────────────┼────────────┤");

        // Вывод данных с форматированием
        for (Order order : orders) {
            String formattedDate = formatDateTime(order.getDateOrder());
            String formattedLine = String.format("│ %-3d │ %-16s │ %-26s │ %-6d │ %-19s │ %-13s │ %10.2f │",
                    order.getId(),
                    truncate(order.getCustomerName(), 16),
                    truncate(order.getProductName(), 26),
                    order.getQuantity(),
                    formattedDate,
                    truncate(order.getStatusName(), 13),
                    order.getTotalAmount());

            log.info(formattedLine);
        }

        log.info("└─────┴──────────────────┴────────────────────────────┴────────┴─────────────────────┴───────────────┴────────────┘");
    }

    /**
     * Форматирование даты
     * @param dateTime Дата и время
     * @return String
     */
    private String formatDateTime(java.time.LocalDateTime dateTime) {
        if (dateTime == null) {
            return "N/A";
        }
        // Форматируем до минут: ГГГГ-ММ-ДД ЧЧ:мм
        return dateTime.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    /**
     * Обрезка длины строки. Вспомогательный метод вывода в таблицы в консоли
     * @param text Обрезаемый текст
     * @param maxLength Максимальная длина текста
     * @return Начальная часть текста, не превышающая <code>maxLength</code> символов
     */
    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        return text.length() > maxLength ? text.substring(0, maxLength - 3) + "..." : text;
    }
}