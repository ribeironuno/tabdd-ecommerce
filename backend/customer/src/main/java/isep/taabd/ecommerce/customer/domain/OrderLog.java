package isep.taabd.ecommerce.customer.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "order_logs")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrderLog {
    @Id
    private long id;

    private long orderId;

    private OrderLogAuthor author;

    private LocalDate createdAt;

    private OrderStatus status;

    private Address location;

    private String notes;

    public OrderLog(OrderLogAuthor author) {
        this.author = author;
        this.status = OrderStatus.ACCEPTED;
        this.createdAt = LocalDate.now();
    }

    public OrderLog(long id) {
        this.id = id;
    }
}
