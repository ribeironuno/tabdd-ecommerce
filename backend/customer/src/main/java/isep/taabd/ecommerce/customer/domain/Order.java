package isep.taabd.ecommerce.customer.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Order {

    @Id
    private long id;

    private UUID publicId;

    private long customerId;

    private LocalDate createdAt;

    private String shippingCode;

    private String voucherId;

    private float total;

    private float discount;

    private float shippingFee;

    private OrderStatus status;

    @Transient
    private List<OrderItem> items;

    @Transient
    private List<OrderLog> orderLogs;

    private Address deliveryAddress;

    public Order(long customerId, Address deliveryAddress, float total, float discount, float shippingFee,
                 List<OrderItem> items) {

        this.publicId = UUID.randomUUID();
        this.customerId = customerId;
        this.deliveryAddress = deliveryAddress;
        this.createdAt = LocalDate.now();
        this.shippingCode = null;
        this.total = total;
        this.discount = discount;
        this.shippingFee = shippingFee;
        this.status = OrderStatus.ACCEPTED;
        this.items = items;
    }
}
