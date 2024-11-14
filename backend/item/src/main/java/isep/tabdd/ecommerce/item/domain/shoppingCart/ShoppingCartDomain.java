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

    private List<String> voucherIds;
    private BigDecimal shippingCost;
    private BigDecimal total;
    private BigDecimal discount;

    public void clear() {
        this.schemaVersion++;
        checkout = null;
        this.shoppingCartItems = new ArrayList<>();
        this.voucherIds = new ArrayList<>();
        this.shippingCost = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;
        this.discount = BigDecimal.ZERO;
    }

}