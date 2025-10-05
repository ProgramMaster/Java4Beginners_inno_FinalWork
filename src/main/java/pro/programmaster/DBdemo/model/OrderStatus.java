package pro.programmaster.DBdemo.model;

import lombok.*;

import javax.persistence.*;

/**
 * Справочник статусов заказов
 * Минималистичная сущность с Lombok
 */
@Entity
@Table(name = "order_status")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderStatus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name", nullable = false, unique = true, length = 50)
    private String name;
}