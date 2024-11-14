package isep.tabdd.ecommerce.item.dtos.revolut.auxiliary;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class AmountRevolutDto {

    @JsonProperty("value")
    private int value;

    @JsonProperty("currency")
    private String currency;

}
