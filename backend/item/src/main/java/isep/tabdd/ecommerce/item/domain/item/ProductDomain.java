package isep.tabdd.ecommerce.item.domain.item;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Document(collection = "products")
public class ProductDomain extends ItemDomain {

    private List<WarehouseStockDomain> warehouseStocks;
    private String attribute;
    private List<AttributeDomain> physicalAttributes;
    private List<AttributeDomain> technicalAttributes;
    private String generalCategory;
    // Used for Tree Pattern
    private List<String> ancestorCategories;
}