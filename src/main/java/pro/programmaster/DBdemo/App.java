package pro.programmaster.DBdemo;

import pro.programmaster.DBdemo.config.DatabaseConfig;
import pro.programmaster.DBdemo.config.PropertiesLoader;
import pro.programmaster.DBdemo.dao.CustomerRepository;
import pro.programmaster.DBdemo.dao.OrderRepository;
import pro.programmaster.DBdemo.dao.ProductRepository;
import pro.programmaster.DBdemo.dao.JdbcTemplate;
import pro.programmaster.DBdemo.model.Customer;
import pro.programmaster.DBdemo.model.Order;
import pro.programmaster.DBdemo.model.Product;
import pro.programmaster.DBdemo.service.DatabaseMigrationService;
import pro.programmaster.DBdemo.service.EcommerceService;
import lombok.extern.slf4j.Slf4j;


import java.math.BigDecimal;
import java.util.List;

/**
 * Главный класс приложения - точка входа
 * @Slf4j для логирования вместо System.out.println
 */
@Slf4j
public class App {

    public static void main(String[] args) {
        try {
            new App().run();
        } catch (Exception e) {
            log.error("❌ Application error", e);
        }
    }

    public void run() {
        try {
            log.info("🚀 Starting ECommerce Application...");

            // Инициализация конфигурации
            PropertiesLoader propertiesLoader = new PropertiesLoader();
            DatabaseConfig databaseConfig = propertiesLoader.createDatabaseConfig();

            // Запуск миграций БД
            DatabaseMigrationService migrationService = new DatabaseMigrationService(databaseConfig);
            migrationService.migrate();

            // Инициализация репозиториев и сервиса
            EcommerceService ecommerceService = createEcommerceService(databaseConfig);

            // Демонстрация работы приложения
            demonstrateApplication(ecommerceService);

            log.info("✅ Application completed successfully!");

        } catch (Exception e) {
            log.error("❌ Application execution failed", e);
            throw new RuntimeException("Application execution failed", e);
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
        log.info("\n🎯 Demonstrating application features...");

        demonstrateCreateOperations(service);  // Создание данных
        demonstrateOrderOperations(service);   // Работа с заказами
        demonstrateReadOperations(service);    // Чтение данных
        demonstrateUpdateOperations(service);  // Обновление данных
        demonstrateFinalState(service);        // Финальное состояние
    }

    private void demonstrateCreateOperations(EcommerceService service) {
        log.info("\n📦 1. Creating new product and customer...");

        Product product = service.createProduct(
                "Игровая консоль Nintendo Switch",
                new BigDecimal("29999.00"),
                25,
                "Электроника"
        );
        log.info("✅ Created product: {}", product);


        Customer customer = service.createCustomer(
                "Анна",
                "Иванова",
                "+79161238888",
                "anna.ivanova@mail.ru"
        );
        log.info("✅ Created customer: {}", customer);
    }

    private void demonstrateOrderOperations(EcommerceService service) {
        log.info("\n🛒 2. Creating order...");

        Order order = service.createOrder(1, 1, 3);
        log.info("✅ Created order: {}", order);
    }

    private void demonstrateReadOperations(EcommerceService service) {
        log.info("\n📋 3. Reading last 5 orders...");

        List<Order> orders = service.getLastOrders(5);
        printOrdersTable(orders);
    }

    private void demonstrateUpdateOperations(EcommerceService service) {
        log.info("\n💰 4. Updating product...");

        Product updated = service.updateProductPriceAndQuantity(
                1,
                new BigDecimal("84999.00"),
                10
        );
        log.info("✅ Updated product: {}", updated);
    }

    private void demonstrateFinalState(EcommerceService service) {
        log.info("\n📊 Final state:");

        List<Product> products = service.getAllProducts();
        log.info("📦 Total products: {}", products.size());

        List<Customer> customers = service.getAllCustomers();
        log.info("👥 Total customers: {}", customers.size());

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
                    order.getDateOrder().toString().replace("T", " "),
                    truncate(order.getStatusName(), 13),
                    order.getTotalAmount());

            log.info(formattedLine);
        }

        log.info("└─────┴──────────────────┴────────────────────────────┴────────┴─────────────────────┴───────────────┴────────────┘");
    }

    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        return text.length() > maxLength ? text.substring(0, maxLength - 3) + "..." : text;
    }
}