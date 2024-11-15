package isep.tabdd.ecommerce.item.dtos.order;

import isep.tabdd.ecommerce.item.domain.shoppingCart.ShoppingCartDomain;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateOrderDto {

    private String accountId;

    private float total;

    private float discount;

    private float shippingFee;

    private AddressDto deliveryAddress;

    private List<OrderItemDto> orderItems;

    private String voucherId;


    public CreateOrderDto(ShoppingCartDomain shoppingCartDomain) {
        this.accountId = shoppingCartDomain.getCustomerId();
        this.total = shoppingCartDomain.getTotal().floatValue();
        this.discount = shoppingCartDomain.getDiscount().floatValue();
        this.shippingFee = shoppingCartDomain.getShippingCost().floatValue();
        this.orderItems = shoppingCartDomain.getShoppingCartItems().stream()
                .map(OrderItemDto::new)
                .toList();
        this.voucherId = shoppingCartDomain.getVoucherId();
        this.deliveryAddress = shoppingCartDomain.getDeliveryAddress().addressDto();
    }

}
