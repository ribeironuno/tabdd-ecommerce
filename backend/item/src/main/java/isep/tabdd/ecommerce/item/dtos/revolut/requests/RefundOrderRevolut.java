package isep.tabdd.ecommerce.item.dtos.revolut.requests;

import com.fasterxml.jackson.annotation.JsonProperty;
import isep.tabdd.ecommerce.item.dtos.revolut.auxiliary.MerchantOrderData;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class RefundOrderRevolut {

    @JsonProperty("amount")
    private int amount;

    @JsonProperty("description")
    private String description;

    @JsonProperty("merchant_order_data")
    private MerchantOrderData merchantOrderData;

    @JsonProperty("metadata")
    private Map<String, String> metadata = new HashMap<>();

}
