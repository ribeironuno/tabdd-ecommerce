package isep.tabdd.ecommerce.item.dtos.order;

import com.fasterxml.jackson.annotation.JsonProperty;
import isep.tabdd.ecommerce.item.domain.shoppingCart.ShoppingCartItemDomain;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemDto {

    @JsonProperty("public_id")
    private String publicId;

    @JsonProperty("name")
    private String name;

    @JsonProperty("quantity")
    private int quantity;

    @JsonProperty("unit_sale_price")
    private float unitSalePrice;

    public OrderItemDto(ShoppingCartItemDomain shoppingCartItemDomain) {
        this.publicId = shoppingCartItemDomain.getId();
        this.name = shoppingCartItemDomain.getName();
        this.quantity = shoppingCartItemDomain.getQuantity();
        this.unitSalePrice = shoppingCartItemDomain.getPurchasePrice().floatValue();
    }

}