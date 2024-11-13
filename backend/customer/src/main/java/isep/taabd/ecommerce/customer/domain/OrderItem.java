package isep.taabd.ecommerce.customer.domain;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;


@NoArgsConstructor
@AllArgsConstructor
@Data
public class OrderItem {

    private long id;

    private UUID publicId;

    private long orderId;

    private String name;

    private int quantity;

    private float unitSalePrice;

    public OrderItem(UUID publicId, String name, int quantity, float unitSalePrice) {
        this.publicId = publicId;
        this.name = name;
        this.quantity = quantity;
        this.unitSalePrice = unitSalePrice;
    }
}
