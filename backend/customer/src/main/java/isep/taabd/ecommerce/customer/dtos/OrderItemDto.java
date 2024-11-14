package isep.taabd.ecommerce.customer.dtos;

import lombok.Data;

@Data
public class OrderItemDto {

    private String publicId;

    private String name;

    private int quantity;

    private float unitSalePrice;
}
