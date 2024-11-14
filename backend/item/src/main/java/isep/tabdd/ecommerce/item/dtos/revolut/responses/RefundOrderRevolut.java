package isep.tabdd.ecommerce.item.dtos.revolut.responses;

import com.fasterxml.jackson.annotation.JsonProperty;
import isep.tabdd.ecommerce.item.dtos.revolut.auxiliary.AmountRevolutDto;
import isep.tabdd.ecommerce.item.dtos.revolut.auxiliary.PaymentRevolutDto;
import isep.tabdd.ecommerce.item.dtos.revolut.auxiliary.RelatedOrderRevolutDto;
import lombok.Data;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class RefundOrderRevolut {

    @JsonProperty("id")
    private String id;

    @JsonProperty("type")
    private String type; // PAYMENT, REFUND, CHARGEBACK

    @JsonProperty("state")
    private String state; // PENDING, PROCESSING, AUTHORISED, COMPLETED, CANCELLED, FAILED

    @JsonProperty("created_at")
    private Date createdAt;

    @JsonProperty("updated_at")
    private Date updatedAt;

    @JsonProperty("description")
    private String description;

    @JsonProperty("merchant_order_ext_ref")
    private String merchantOrderExtRef;

    @JsonProperty("email")
    private String email;

    @JsonProperty("order_amount")
    private AmountRevolutDto orderAmount;

    @JsonProperty("order_outstanding_amount")
    private AmountRevolutDto orderOutstandingAmount;

    @JsonProperty("metadata")
    private Map<String, String> metadata = new HashMap<>();

    @JsonProperty("payments")
    private List<PaymentRevolutDto> payments;

    @JsonProperty("related")
    private List<RelatedOrderRevolutDto> related;

}
