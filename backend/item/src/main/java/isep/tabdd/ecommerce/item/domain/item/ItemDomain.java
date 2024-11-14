package isep.tabdd.ecommerce.item.domain.item;

import org.springframework.data.annotation.Id;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public abstract class ItemDomain {

    @Id
    private String id;
    private int schemaVersion;
    private String name;
    private String description;
    private String brand;
    private List<String> suppliersList;
    private String primarySupplier;
    private double iva;
    private BigDecimal salePrice;
    private BigDecimal purchasePrice;
    private int purchaseCounter;
    private List<PriceHistoryDomain> priceHistory;
    private List<WarehouseDomain> warehousesList;
    private List<ReviewDomain> reviews;
    private double averageRating;
    // Used for Computed Pattern
    private int numReviews;
    private int totalRating;
}
