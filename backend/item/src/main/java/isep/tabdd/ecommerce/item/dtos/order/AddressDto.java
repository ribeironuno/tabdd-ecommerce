package isep.tabdd.ecommerce.item.dtos.order;

import lombok.Data;

@Data
public class AddressDto {

    private String country;

    private String city;

    private String street;

    private String postalCode;
}
