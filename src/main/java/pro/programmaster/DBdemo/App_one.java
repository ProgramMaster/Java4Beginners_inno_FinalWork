package pro.programmaster.DBdemo;

import pro.programmaster.DBdemo.config.DatabaseConfig;
import pro.programmaster.DBdemo.config.PropertiesLoader;
import pro.programmaster.DBdemo.dao.CustomerRepository;
import pro.programmaster.DBdemo.dao.JdbcTemplate;
import pro.programmaster.DBdemo.dao.OrderRepository;
import pro.programmaster.DBdemo.dao.ProductRepository;
import pro.programmaster.DBdemo.model.Customer;
import pro.programmaster.DBdemo.model.Order;
import pro.programmaster.DBdemo.model.Product;
import pro.programmaster.DBdemo.service.DatabaseMigrationService;
import pro.programmaster.DBdemo.service.EcommerceService;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/**
 * Главный класс приложения - точка входа
 */
@Slf4j
public class App_one {

    public static void main(String[] args) {
        try {
            new App_one().run();
        } catch (Exception e) {
            log.error("❌ Application error", e);
        }
    }

    public void run() {
        try {
            log.info("🚀 Starting ECommerce Application...");

            // Отключаем логи Flyway
            System.setProperty("flyway.loggers", "slf4j");
            java.util.logging.Logger.getLogger("org.flywaydb").setLevel(java.util.logging.Level.WARNING);

            // Инициализация конфигурации
            PropertiesLoader propertiesLoader = new PropertiesLoader();
            DatabaseConfig databaseConfig = propertiesLoader.createDatabaseConfig();

            log.info("🔧 Database URL: {}", databaseConfig.getUrl());

            // Диагностика перед миграцией
            DatabaseMigrationService migrationService = new DatabaseMigrationService(databaseConfig);

            // Запуск миграций БД
            log.info("🔄 Running database migrations...");
            migrationService.migrate();
            log.info("✅ Migrations completed");

            // Проверка существования таблиц
            checkTablesExist(databaseConfig);

            // Инициализация репозиториев и сервиса
            EcommerceService ecommerceService = createEcommerceService(databaseConfig);

            // Демонстрация работы приложения
            demonstrateApplication(ecommerceService);

            log.info("✅ Application completed successfully!");

        } catch (Exception e) {
            log.error("❌ Application execution failed: {}", e.getMessage());
            if (!(e.getCause() instanceof java.sql.SQLException)) {
                log.debug("Debug info:", e);
            }
        }
    }

    /**
     * Создание сервиса с зависимостями
     */
    private EcommerceService createEcommerceService(DatabaseConfig databaseConfig) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(databaseConfig);

        ProductRepository productRepository = new ProductRepository(jdbcTemplate);
        CustomerRepository customerRepository = new CustomerRepository(jdbcTemplate);
        OrderRepository orderRepository = new OrderRepository(jdbcTemplate);

        return new EcommerceService(productRepository, customerRepository, orderRepository);
    }

    /**
     * Демонстрация основных возможностей приложения
     */
    private void demonstrateApplication(EcommerceService service) {
        log.info("\n🎯 Demonstrating application features...");

        demonstrateCreateOperations(service);  // Создание данных
        demonstrateOrderOperations(service);   // Работа с заказами
        demonstrateReadOperations(service);    // Чтение данных
        demonstrateUpdateOperations(service);  // Обновление данных
        demonstrateFinalState(service);        // Финальное состояние
    }

    private void demonstrateCreateOperations(EcommerceService service) {
        log.info("\n📦 1. Creating new product and customer...");

        // Создаем продукт
        Product product = service.createProduct(
                "Игровая консоль Nintendo Switch",
                new BigDecimal("29999.00"),
                25,
                "Электроника"
        );
        log.info("✅ Created product: {}", product);

        // Используем уникальные данные для каждого запуска
        String timestamp = String.valueOf(System.currentTimeMillis());
        Customer customer = service.createCustomer(
                "Анна",
                "Иванова",
                "+7916123" + timestamp.substring(7), // Уникальный телефон
                "anna.ivanova." + timestamp + "@mail.ru" // Уникальный email
        );
        log.info("✅ Created customer: {}", customer);
    }

    private void demonstrateOrderOperations(EcommerceService service) {
        log.info("\n🛒 2. Creating order...");

        // Создаем заказ (используем существующие ID 1 и 1)
        Order order = service.createOrder(1, 1, 2);
        log.info("✅ Created order: {}", order);
    }

    private void demonstrateReadOperations(EcommerceService service) {
        log.info("\n📋 3. Reading last 5 orders...");

        List<Order> orders = service.getLastOrders(5);
        printOrdersTable(orders);
    }

    private void demonstrateUpdateOperations(EcommerceService service) {
        log.info("\n💰 4. Updating product price and quantity...");

        Product updated = service.updateProductPriceAndQuantity(
                1,
                new BigDecimal("84999.00"),
                10
        );
        log.info("✅ Updated product: {}", updated);
    }

    private void demonstrateFinalState(EcommerceService service) {
        log.info("\n📊 Final state:");

        // Показываем все продукты
        List<Product> products = service.getAllProducts();
        log.info("📦 Total products: {}", products.size());
        products.forEach(product -> log.info("   - {}", product));

        // Показываем всех клиентов
        List<Customer> customers = service.getAllCustomers();
        log.info("👥 Total customers: {}", customers.size());
        customers.forEach(customer -> log.info("   - {}", customer));

        // Показываем последние заказы
        List<Order> orders = service.getLastOrders(3);
        log.info("🛒 Recent orders: {}", orders.size());
    }

    /**
     * Красивый вывод таблицы заказов
     */
    private void printOrdersTable(List<Order> orders) {
        if (orders.isEmpty()) {
            log.info("No orders found");
            return;
        }

        // Вывод заголовка таблицы
        log.info("┌─────┬──────────────────┬────────────────────────────┬────────┬─────────────────────┬───────────────┬────────────┐");
        log.info("│ ID  │ Customer         │ Product                    │ Qty    │ Date                │ Status        │ Amount     │");
        log.info("├─────┼──────────────────┼────────────────────────────┼────────┼─────────────────────┼───────────────┼────────────┤");

        // Вывод данных с форматированием
        for (Order order : orders) {
            String formattedLine = String.format("│ %-3d │ %-16s │ %-26s │ %-6d │ %-19s │ %-13s │ %10.2f │",
                    order.getId(),
                    truncate(order.getCustomerName(), 16),
                    truncate(order.getProductName(), 26),
                    order.getQuantity(),
                    order.getDateOrder() != null ? order.getDateOrder().toString().replace("T", " ").substring(0,16) : "N/A",
                    truncate(order.getStatusName(), 13),
                    order.getTotalAmount() != null ? order.getTotalAmount() : 0.0);

            log.info(formattedLine);
        }

        log.info("└─────┴──────────────────┴────────────────────────────┴────────┴─────────────────────┴───────────────┴────────────┘");
    }

    /**
     * Обрезка строки до указанной длины
     */
    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        return text.length() > maxLength ? text.substring(0, maxLength - 3) + "..." : text;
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
            boolean allTablesExist = true;

            for (String table : tables) {
                try {
                    stmt.executeQuery("SELECT 1 FROM " + table + " LIMIT 1");
                    log.info("✅ Table '{}' exists", table);
                } catch (SQLException e) {
                    log.error("❌ Table '{}' does not exist or is empty", table);
                    allTablesExist = false;
                }
            }

            if (allTablesExist) {
                log.info("✅ All database tables created successfully");
            } else {
                log.error("❌ Some tables are missing. Check Flyway migration logs.");
            }

        } catch (SQLException e) {
            log.error("❌ Error checking tables: {}", e.getMessage());
        }
    }
}