package isep.tabdd.ecommerce.item.dtos.order;

import com.fasterxml.jackson.annotation.JsonProperty;
import isep.tabdd.ecommerce.item.domain.shoppingCart.ShoppingCartDomain;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ValidateVoucherDto {

    @JsonProperty("account_id")
        private String accountId;

    @JsonProperty("voucher_id")
    private Integer voucherId;

}