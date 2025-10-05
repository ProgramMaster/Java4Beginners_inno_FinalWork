package pro.programmaster.DBdemo.model;

import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;

/**
 * Сущность товара с JPA аннотациями для ORM маппинга
 * Lombok генерирует геттеры, сеттеры, конструкторы, toString, equals и hashCode
 */
@Entity
@Table(name = "product")
@Data // Генерирует геттеры, сеттеры, toString, equals, hashCode
@NoArgsConstructor // Генерирует конструктор без аргументов
@AllArgsConstructor // Генерирует конструктор со всеми аргументами
@Builder // Генерирует builder pattern
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "category", nullable = false, length = 50)
    private String category;
}