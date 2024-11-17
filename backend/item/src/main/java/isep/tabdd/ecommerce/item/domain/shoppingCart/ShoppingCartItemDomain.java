package isep.tabdd.ecommerce.item.domain.shoppingCart;

import isep.tabdd.ecommerce.item.dtos.revolut.auxiliary.LineItemRevolut;
import isep.tabdd.ecommerce.item.dtos.revolut.auxiliary.QuantityRevolut;
import isep.tabdd.ecommerce.item.utils.NumericConversionUtils;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@NoArgsConstructor
public class ShoppingCartItemDomain {

    private String id;
    private String name;
    private String type;
    private Map<String, Integer> warehouseMap;
    private BigDecimal purchasePrice;
    private int quantity;

    public LineItemRevolut toRevolutItemLine() {
        QuantityRevolut quantityRevolut = new QuantityRevolut();
        quantityRevolut.setValue(this.quantity);
        quantityRevolut.setUnit("UN");

        LineItemRevolut lineItemRevolut = new LineItemRevolut();
        lineItemRevolut.setName(this.name);
        if (type != null && type.equalsIgnoreCase("service")) {
            lineItemRevolut.setType("service");
        } else {
            lineItemRevolut.setType("physical");
        }
        lineItemRevolut.setQuantity(quantityRevolut);
        lineItemRevolut.setUnitPriceAmount(NumericConversionUtils.bigDecimalToInt(purchasePrice, 2));
        lineItemRevolut.setTotalAmount(NumericConversionUtils.bigDecimalToInt(purchasePrice, 2));
        return lineItemRevolut;
    }

}
