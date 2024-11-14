package isep.tabdd.ecommerce.item.dtos.revolut.requests;

import com.fasterxml.jackson.annotation.JsonProperty;
import isep.tabdd.ecommerce.item.dtos.revolut.auxiliary.LineItemRevolut;
import isep.tabdd.ecommerce.item.dtos.revolut.auxiliary.MerchantOrderData;
import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class CreateOrderRevolut {

    @JsonProperty("amount")
    private int amount;

    @JsonProperty("currency")
    private String currency;

    @JsonProperty("description")
    private String description;

    @JsonProperty("enforce_challenge")
    private String enforceChallenge = "automatic";

    @JsonProperty("merchant_order_data")
    private MerchantOrderData merchantOrderData;

    @JsonProperty("capture_mode")
    private String captureMode = "automatic"; // automatic or manual

    @JsonProperty("redirect_url")
    private String redirectUrl;

    @JsonProperty("line_items")
    private List<LineItemRevolut> lineItems;

    @JsonProperty("metadata")
    private Map<String, String> metadata = new HashMap<>();

}
