package isep.tabdd.ecommerce.item.dtos.revolut.auxiliary;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class OrderAmountRevolutDto {

    @JsonProperty("amount")
    private int amount;

    @JsonProperty("currency")
    private String currency;

}
