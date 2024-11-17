package isep.tabdd.ecommerce.item.domain.item;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PriceHistoryDomain {

    private String startDate;
    private String endDate;
    private BigDecimal price;
}
