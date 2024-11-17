package isep.taabd.ecommerce.customer.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrderLog {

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
}
