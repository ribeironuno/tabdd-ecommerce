package isep.tabdd.ecommerce.item.dtos.revolut.auxiliary;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ChecksRevolutDto {

    @JsonProperty("three_ds")
    private ThreeDsRevolutDto threeDs;

    @JsonProperty("cvv_verification")
    private String cvvVerification;

}
