package pro.programmaster.DBdemo.dao;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import pro.programmaster.DBdemo.model.Order;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Репозиторий для работы с заказами
 */
@Slf4j
@RequiredArgsConstructor
public class OrderRepository {
    private final JdbcTemplate jdbcTemplate;

    /**
     * Создание нового заказа
     */
    public Order create(Order order) {
        String sql = "INSERT INTO orders (product_id, customer_id, date_order, quantity, status_id) VALUES (?, ?, ?, ?, ?)";

        Integer generatedId = jdbcTemplate.executeInsert(sql,
                order.getProductId(),
                order.getCustomerId(),
                order.getDateOrder(),
                order.getQuantity(),
                order.getStatusId()
        );

        order.setId(generatedId);
        return order;
    }

    /**
     * Получение последних заказов с JOIN информацией
     */
    public List<Order> findLastOrders(int limit) {
        String sql = """
            SELECT 
                o.id, o.product_id, o.customer_id, o.date_order, o.quantity, o.status_id,
                p.description as product_name,
                c.first_name || ' ' || c.last_name as customer_name,
                os.name as status_name,
                (o.quantity * p.price) as total_amount
            FROM orders o
            JOIN product p ON o.product_id = p.id
            JOIN customer c ON o.customer_id = c.id
            JOIN order_status os ON o.status_id = os.id
            ORDER BY o.date_order DESC
            LIMIT ?
            """;

        return jdbcTemplate.query(sql, this::mapOrderWithJoins, limit);
    }

    /**
     * Удаление тестовых заказов
     */
    public void deleteTestOrders() {
        String sql = "DELETE FROM orders WHERE id IN (SELECT o.id FROM orders o JOIN product p ON o.product_id = p.id WHERE p.description LIKE '%TEST%')";
        jdbcTemplate.executeUpdate(sql);
    }

    /**
     * Маппинг ResultSet в объект Order с JOIN данными
     */
    private Order mapOrderWithJoins(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setProductId(rs.getInt("product_id"));
        order.setCustomerId(rs.getInt("customer_id"));
        order.setDateOrder(rs.getTimestamp("date_order").toLocalDateTime());
        order.setQuantity(rs.getInt("quantity"));
        order.setStatusId(rs.getInt("status_id"));
        order.setProductName(rs.getString("product_name"));
        order.setCustomerName(rs.getString("customer_name"));
        order.setStatusName(rs.getString("status_name"));
        order.setTotalAmount(rs.getDouble("total_amount"));
        return order;
    }
}