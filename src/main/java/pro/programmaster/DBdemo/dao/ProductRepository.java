package pro.programmaster.DBdemo.dao;

import pro.programmaster.DBdemo.model.Product;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с товарами используя JdbcTemplate
 * @Slf4j для логирования, @RequiredArgsConstructor для инъекции зависимостей
 */
@Slf4j
@RequiredArgsConstructor
public class ProductRepository {
    private final JdbcTemplate jdbcTemplate;

    /**
     * Создание нового товара
     */
    public Product create(Product product) {
        String sql = "INSERT INTO product (description, price, quantity, category) VALUES (?, ?, ?, ?)";

        Integer generatedId = jdbcTemplate.executeInsert(sql,
                product.getDescription(),
                product.getPrice(),
                product.getQuantity(),
                product.getCategory()
        );

        product.setId(generatedId);
        log.info("Created product: {}", product);
        return product;
    }

    /**
     * Поиск товара по ID
     */
    public Optional<Product> findById(Integer id) {
        String sql = "SELECT * FROM product WHERE id = ?";
        Product product = jdbcTemplate.queryForObject(sql, this::mapProduct, id);
        return Optional.ofNullable(product);
    }

    /**
     * Получение всех товаров
     */
    public List<Product> findAll() {
        String sql = "SELECT * FROM product ORDER BY id";
        return jdbcTemplate.query(sql, this::mapProduct);
    }

    /**
     * Обновление товара
     */
    public Product update(Product product) {
        String sql = "UPDATE product SET description = ?, price = ?, quantity = ?, category = ? WHERE id = ?";

        int affectedRows = jdbcTemplate.executeUpdate(sql,
                product.getDescription(),
                product.getPrice(),
                product.getQuantity(),
                product.getCategory(),
                product.getId()
        );

        if (affectedRows == 0) {
            throw new RuntimeException("Product not found with id: " + product.getId());
        }

        log.info("Updated product: {}", product);
        return product;
    }

    /**
     * Удаление товара по ID
     */
    public void delete(Integer id) {
        String sql = "DELETE FROM product WHERE id = ?";
        jdbcTemplate.executeUpdate(sql, id);
        log.info("Deleted product with id: {}", id);
    }

    /**
     * Поиск товаров по категории
     */
    public List<Product> findByCategory(String category) {
        String sql = "SELECT * FROM product WHERE category = ? ORDER BY id";
        return jdbcTemplate.query(sql, this::mapProduct, category);
    }

    /**
     * Маппинг ResultSet в объект Product
     */
    private Product mapProduct(ResultSet rs) throws SQLException {
        return Product.builder()
                .id(rs.getInt("id"))
                .description(rs.getString("description"))
                .price(rs.getBigDecimal("price"))
                .quantity(rs.getInt("quantity"))
                .category(rs.getString("category"))
                .build();
    }
}