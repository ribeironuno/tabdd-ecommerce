package isep.tabdd.ecommerce.item.dtos.revolut.auxiliary;

import lombok.Data;

@Data
public class FeeRevolutDto {

    private String type;

    private int amount;

    private String currency;

}
