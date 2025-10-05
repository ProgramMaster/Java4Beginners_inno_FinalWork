package pro.programmaster.DBdemo.model;

import lombok.*;

import javax.persistence.*;

/**
 * Сущность покупателя с JPA аннотациями
 * Lombok генерирует boilerplate код
 */
@Entity
@Table(name = "customer")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(name = "phone", nullable = false, unique = true, length = 15)
    private String phone;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    /**
     * Вспомогательный метод для получения полного имени
     * Lombok не генерирует этот метод, поэтому пишем вручную
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
}