package isep.tabdd.ecommerce.item.dtos.revolut.auxiliary;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class PaymentRevolutDto {
    private String id;

    private String state;

    @JsonProperty("created_at")
    private Date createdAt;

    @JsonProperty("updated_at")
    private Date updatedAt;

    private double amount;
    private String currency;

    @JsonProperty("settled_amount")
    private double settledAmount;

    @JsonProperty("settled_currency")
    private String settledCurrency;

    @JsonProperty("risk_level")
    private String riskLevel;

    private List<FeeRevolutDto> fees;

    @JsonProperty("payment_method")
    private PaymentMethodRevolutDto paymentMethod;
}
