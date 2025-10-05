package pro.programmaster.DBdemo.dao;

import pro.programmaster.DBdemo.model.Customer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с покупателями
 */
@Slf4j
@RequiredArgsConstructor
public class CustomerRepository {
    private final JdbcTemplate jdbcTemplate;

    /**
     * Создание нового покупателя
     */
    public Customer create(Customer customer) {
        String sql = "INSERT INTO customer (first_name, last_name, phone, email) VALUES (?, ?, ?, ?) ON CONFLICT DO NOTHING";

        Integer generatedId = jdbcTemplate.executeInsert(sql,
                customer.getFirstName(),
                customer.getLastName(),
                customer.getPhone(),
                customer.getEmail()
        );

        customer.setId(generatedId);
        log.info("Created customer: {}", customer);
        return customer;
    }

    /**
     * Поиск покупателя по ID
     */
    public Optional<Customer> findById(Integer id) {
        String sql = "SELECT * FROM customer WHERE id = ?";
        Customer customer = jdbcTemplate.queryForObject(sql, this::mapCustomer, id);
        return Optional.ofNullable(customer);
    }

    /**
     * Поиск покупателя по Email
     */
    public Optional<Customer> findByEmail(String email) {
        String sql = "SELECT * FROM customer WHERE email = ?";
        Customer customer = jdbcTemplate.queryForObject(sql, this::mapCustomer, email);
        return Optional.ofNullable(customer);
    }

    /**
     * Получение всех покупателей
     */
    public List<Customer> findAll() {
        String sql = "SELECT * FROM customer ORDER BY id";
        return jdbcTemplate.query(sql, this::mapCustomer);
    }

    /**
     * Удаление покупателя по ID
     */
    public void delete(Integer id) {
        String sql = "DELETE FROM customer WHERE id = ?";
        jdbcTemplate.executeUpdate(sql, id);
        log.info("Deleted customer with id: {}", id);
    }

    /**
     * Маппинг ResultSet в объект Customer
     */
    private Customer mapCustomer(ResultSet rs) throws SQLException {
        return Customer.builder()
                .id(rs.getInt("id"))
                .firstName(rs.getString("first_name"))
                .lastName(rs.getString("last_name"))
                .phone(rs.getString("phone"))
                .email(rs.getString("email"))
                .build();
    }
}
