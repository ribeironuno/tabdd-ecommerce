package isep.tabdd.ecommerce.item.dtos;

import lombok.Data;

import java.util.List;

@Data
public class MinStockProductDto {

    private String productName;

    private String productId;

    private List<String> suppliers;

    private List<MinStockProductInfo> warehouseLimits;

    @Data
    public static class MinStockProductInfo {
        private String warehouseCode;

        private int liveStock;

        private int stock;

        private int minStock;
    }

}