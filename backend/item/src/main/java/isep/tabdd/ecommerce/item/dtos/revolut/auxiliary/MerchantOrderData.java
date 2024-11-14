package isep.tabdd.ecommerce.item.dtos.revolut.auxiliary;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MerchantOrderData {

    @JsonProperty("reference")
    private String reference;

}
