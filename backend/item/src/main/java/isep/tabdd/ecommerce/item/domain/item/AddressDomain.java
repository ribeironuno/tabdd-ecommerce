package isep.tabdd.ecommerce.item.domain.item;

import lombok.Data;

@Data
public class AddressDomain {

    private String country;
    private String city;
    private String street;
    private String postalCode;
}
