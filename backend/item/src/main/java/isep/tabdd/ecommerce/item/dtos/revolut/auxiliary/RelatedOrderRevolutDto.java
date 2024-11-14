package isep.tabdd.ecommerce.item.dtos.revolut.auxiliary;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class RelatedOrderRevolutDto {

    @JsonProperty("id")
    private String id;

    @JsonProperty("type")
    private String type;

    @JsonProperty("state")
    private String state;

    @JsonProperty("amount")
    private AmountRevolutDto amount;

}
