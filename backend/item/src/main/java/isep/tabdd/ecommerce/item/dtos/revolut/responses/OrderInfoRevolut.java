package isep.tabdd.ecommerce.item.dtos.revolut.responses;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import isep.tabdd.ecommerce.item.dtos.revolut.auxiliary.LineItemRevolut;
import isep.tabdd.ecommerce.item.dtos.revolut.auxiliary.MerchantOrderData;
import isep.tabdd.ecommerce.item.dtos.revolut.auxiliary.PaymentRevolutDto;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderInfoRevolut {

    @JsonProperty("id")
    private String id;

    @JsonProperty("token")
    private String token;

    @JsonProperty("type")
    private String type; // payment, payment_request, refund, chargeback, chargeback_reversal, credit_reimbursement

    @JsonProperty("state")
    private String state; // pending, processing, authorised, completed, cancelled, failed

    @JsonProperty("created_at")
    private Date createdAt;

    @JsonProperty("updated_at")
    private Date updatedAt;

    @JsonProperty("amount")
    private int amount;

    @JsonProperty("currency")
    private String currency;

    @JsonProperty("outstanding_amount")
    private int outstandingAmount;

    @JsonProperty("capture_mode")
    private String captureMode; // automatic, manual

    @JsonProperty("description")
    private String description;

    @JsonProperty("checkout_url")
    private String checkoutUrl;

    @JsonProperty("enforce_challenge")
    private String enforceChallenge;

    @JsonProperty("line_items")
    private List<LineItemRevolut> lineItems;

    @JsonProperty("redirect_url")
    private String redirectUrl;

    @JsonProperty("merchant_order_data")
    private MerchantOrderData merchantOrderData;

    @JsonProperty("metadata")
    private Map<String, String> metadata;

    @JsonProperty("payments")
    private List<PaymentRevolutDto> payments;

}
