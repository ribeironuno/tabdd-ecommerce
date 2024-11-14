package isep.tabdd.ecommerce.item.dtos.revolut.auxiliary;

import com.fasterxml.jackson.annotation.JsonProperty;
import isep.tabdd.ecommerce.item.dtos.revolut.enums.RevolutWebhookEvent;
import lombok.Data;

@Data
public class RevolutWebhook {

    @JsonProperty("event")
    private RevolutWebhookEvent event;

    @JsonProperty("order_id")
    private String orderId;

    @JsonProperty("merchant_order_ext_ref")
    private String merchantOrderExtRef;

}