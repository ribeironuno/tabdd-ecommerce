package isep.tabdd.ecommerce.item.domain.shoppingCart;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "shoppingcarts")
public class ShoppingCartDomain {

    @Id
    private String id;
    private int schemaVersion;

    private String customerId;

    private List<ShoppingCartItemDomain> shoppingCartItems;

    private CheckoutInfoDomain checkout;

    private Integer voucherId;
    private BigDecimal shippingCost;
    private BigDecimal total;
    private BigDecimal discount;

    private DeliveryAddressDomain deliveryAddress;

    public void clear() {
        this.schemaVersion++;
        checkout = null;
        this.shoppingCartItems = new ArrayList<>();
        this.voucherId = null;
        this.shippingCost = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;
        this.discount = BigDecimal.ZERO;
    }

}