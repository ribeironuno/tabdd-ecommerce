package isep.taabd.ecommerce.customer.dtos;

import lombok.Data;

import java.util.List;

@Data
public class CreateOrderDto {

    private String accountId;

    private float total;

    private float discount;

    private float shippingFee;

    private AddressDto deliveryAddress;

    private List<OrderItemDto> orderItems;

    private String voucherId;
}
