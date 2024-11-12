package isep.tabdd.ecommerce.item.domain.shoppingCart;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Document(collection = "shoppingcarts")
public class ShoppingCartDomain {

    @Id
    private String id;
    private int schemaVersion;
    private String customerId;
    private List<ShoppingCartItemDomain> shoppingCartItems;
    private double shippingCost;
    private double total;
    private double discount;
}