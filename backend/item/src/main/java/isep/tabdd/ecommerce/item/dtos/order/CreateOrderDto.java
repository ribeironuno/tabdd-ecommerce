package isep.tabdd.ecommerce.item.dtos.order;

import com.fasterxml.jackson.annotation.JsonProperty;
import isep.tabdd.ecommerce.item.domain.shoppingCart.ShoppingCartDomain;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateOrderDto {

    @JsonProperty("account_id")
    private String accountId;

    @JsonProperty("total")
    private float total;

    @JsonProperty("discount")
    private float discount;

    @JsonProperty("shipping_fee")
    private float shippingFee;

    @JsonProperty("delivery_address")
    private AddressDto deliveryAddress;

    @JsonProperty("order_items")
    private List<OrderItemDto> orderItems;

    @JsonProperty("voucher_id")
    private Integer voucherId;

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