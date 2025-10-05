package pro.programmaster.DBdemo.service;

import pro.programmaster.DBdemo.dao.CustomerRepository;
import pro.programmaster.DBdemo.dao.OrderRepository;
import pro.programmaster.DBdemo.dao.ProductRepository;
import pro.programmaster.DBdemo.model.Customer;
import pro.programmaster.DBdemo.model.Order;
import pro.programmaster.DBdemo.model.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;

/**
 * Сервисный слой с бизнес-логикой приложения
 * @Slf4j для логирования, @RequiredArgsConstructor для инъекции зависимостей
 */
@Slf4j
@RequiredArgsConstructor
public class EcommerceService {
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    /**
     * Создание нового товара
     */
    public Product createProduct(String description, BigDecimal price, Integer quantity, String category) {
        Product product = Product.builder()
                .description(description)
                .price(price)
                .quantity(quantity)
                .category(category)
                .build();
        return productRepository.create(product);
    }

    /**
     * Создание нового покупателя
     */
    public Customer createCustomer(String firstName, String lastName, String phone, String email) {
        Customer customer = Customer.builder()
                .firstName(firstName)
                .lastName(lastName)
                .phone(phone)
                .email(email)
                .build();
        return customerRepository.create(customer);
    }

    /**
     * Создание нового заказа
     */
    public Order createOrder(Integer productId, Integer customerId, Integer quantity) {
        Order order = Order.builder()
                .productId(productId)
                .customerId(customerId)
                .quantity(quantity)
                .statusId(1) // статус 1 = "новый"
                .build();
        return orderRepository.create(order);
    }

    /**
     * Получение последних заказов
     */
    public List<Order> getLastOrders(int limit) {
        return orderRepository.findLastOrders(limit);
    }

    /**
     * Обновление цены и количества товара
     */
    public Product updateProductPriceAndQuantity(Integer productId, BigDecimal newPrice, Integer additionalQuantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + productId));

        product.setPrice(newPrice);
        product.setQuantity(product.getQuantity() + additionalQuantity);

        return productRepository.update(product);
    }

    /**
     * Удаление тестовых записей
     *
     * @return
     */
    public Order deleteTestRecords() {
        orderRepository.deleteTestOrders();
        log.info("Три тестовых заказа уделено");
        return null;
    }

    /**
     * Получение всех товаров
     */
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    /**
     * Получение всех покупателей
     */
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    /**
     * Получение товаров по категории
     */
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }
}