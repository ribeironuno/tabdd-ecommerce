package isep.tabdd.ecommerce.item.domain.shoppingCart;

import isep.tabdd.ecommerce.item.dtos.revolut.responses.OrderInfoRevolut;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckoutInfoDomain {

    public CheckoutInfoDomain(OrderInfoRevolut response) {
        this.internalOrderId = response.getMerchantOrderData().getReference();
        this.externalOrderId = response.getId();
        this.checkoutUrl = response.getCheckoutUrl();
        this.createdTime = response.getCreatedAt().getTime();
        this.expiresAt = this.createdTime + 300 * 1000; // + 5 minutes
    }

    private String externalOrderId;
    private String internalOrderId;

    private String checkoutUrl;

    private long expiresAt;

    private long createdTime;

}
