package isep.tabdd.ecommerce.item.dtos;

import lombok.Data;

import java.util.List;

@Data
public class MostVotedItem {

    private String id;
    private String name;
    private int numReviews;
    private List<String> suppliersList;
}
