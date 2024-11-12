package isep.tabdd.ecommerce.item.domain.item;

import lombok.Data;

@Data
public class PriceHistoryDomain {

    private String startDate;
    private String endDate;
    private double price;
}
