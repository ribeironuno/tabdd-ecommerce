package isep.tabdd.ecommerce.item.dtos.order;

import isep.tabdd.ecommerce.item.domain.shoppingCart.ShoppingCartItemDomain;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemDto {

    private String publicId;

    private String name;

    private int quantity;

    private float unitSalePrice;

    public OrderItemDto(ShoppingCartItemDomain shoppingCartItemDomain) {
        this.publicId = shoppingCartItemDomain.getId();
        this.name = shoppingCartItemDomain.getName();
        this.quantity = shoppingCartItemDomain.getQuantity();
        this.unitSalePrice = shoppingCartItemDomain.getPurchasePrice().floatValue();
    }

}
