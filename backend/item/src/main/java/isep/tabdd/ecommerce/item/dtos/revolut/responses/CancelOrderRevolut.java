package isep.tabdd.ecommerce.item.dtos.revolut.responses;

import com.fasterxml.jackson.annotation.JsonProperty;
import isep.tabdd.ecommerce.item.dtos.revolut.auxiliary.OrderAmountRevolutDto;
import lombok.Data;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Data
public class CancelOrderRevolut {

    @JsonProperty("id")
    private String id;

    @JsonProperty("public_id")
    private String publicId;

    @JsonProperty("type")
    private String type;

    @JsonProperty("state")
    private String state;

    @JsonProperty("description")
    private String description;

    @JsonProperty("created_at")
    private Date createdAt;

    @JsonProperty("updated_at")
    private Date updatedAt;

    @JsonProperty("completed_at")
    private Date completedAt;

    @JsonProperty("order_amount")
    private OrderAmountRevolutDto orderAmount;

    @JsonProperty("order_outstanding_amount")
    private OrderAmountRevolutDto outstandingAmount;

    @JsonProperty("metadata")
    private Map<String, String> metadata = new HashMap<>();

}
