package isep.tabdd.ecommerce.item.domain.item;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WarehouseProductStock {

    @Id
    @NotNull
    private String productId;

    @NotNull
    private String warehouseCode;

    private int liveStock;

    private int stock;

    private int minStock;

}
