package isep.tabdd.ecommerce.item.dtos.revolut.auxiliary;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class LineItemRevolut {

    @JsonProperty("name")
    private String name;

    @JsonProperty("type")
    private String type;

    @JsonProperty("quantity")
    private QuantityRevolut quantity;

    @JsonProperty("unit_price_amount")
    private int unitPriceAmount;

    @JsonProperty("total_amount")
    private long totalAmount;

    @JsonProperty("external_id")
    private String externalId;

    @JsonProperty("discounts")
    private List<String> discounts;

    @JsonProperty("taxes")
    private List<String> taxes;

    @JsonProperty("image_urls")
    private List<String> ImageUrls;

    @JsonProperty("description")
    private String description;

    @JsonProperty("url")
    private String url;

}