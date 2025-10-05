package pro.programmaster.DBdemo.model;

import lombok.*;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * Сущность заказа с JPA аннотациями и связями между таблицами
 * Используем @Getter и @Setter вместо @Data для большего контроля
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "product_id", nullable = false)
    private Integer productId;

    @Column(name = "customer_id", nullable = false)
    private Integer customerId;

    @Column(name = "date_order")
    @Builder.Default // Указываем значение по умолчанию для builder
    private LocalDateTime dateOrder = LocalDateTime.now();

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "status_id", nullable = false)
    private Integer statusId;

    // Транзиентные поля для JOIN запросов (не сохраняются в БД)
    @Transient
    private String productName;

    @Transient
    private String customerName;

    @Transient
    private String statusName;

    @Transient
    private Double totalAmount;
}