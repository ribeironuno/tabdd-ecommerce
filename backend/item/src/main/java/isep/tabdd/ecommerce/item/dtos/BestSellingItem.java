package isep.tabdd.ecommerce.item.dtos;

import lombok.Data;

import java.util.List;

@Data
public class BestSellingItem {

    private String id;
    private String name;
    private int purchaseCounter;
    private List<String> suppliersList;
}