package isep.tabdd.ecommerce.item.domain.item;

import lombok.Data;

@Data
public class WarehouseStockDomain {

    private String productId;
    private String warehouseCode;
    private int stock;
    private int liveStock;
    private int minStock;
}
