package isep.tabdd.ecommerce.item.dtos.revolut.auxiliary;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class PaymentMethodRevolutDto {
    private String type;

    @JsonProperty("card_brand")
    private String cardBrand;

    private String funding;

    @JsonProperty("card_country_code")
    private String cardCountryCode;

    @JsonProperty("card_bin")
    private String cardBin;

    @JsonProperty("card_last_four")
    private String cardLastFour;

    @JsonProperty("card_expiry")
    private String cardExpiry;

    @JsonProperty("cardholder_name")
    private String cardholderName;

    private ChecksRevolutDto checks;

}
