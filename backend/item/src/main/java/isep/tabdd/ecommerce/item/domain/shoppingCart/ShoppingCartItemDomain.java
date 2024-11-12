package isep.tabdd.ecommerce.item.domain.shoppingCart;

import lombok.Data;

@Data
public class ShoppingCartItemDomain {

    private String id;
    private String name;
    private String type;
    private double purchasePrice;
    private int quantity;
}
