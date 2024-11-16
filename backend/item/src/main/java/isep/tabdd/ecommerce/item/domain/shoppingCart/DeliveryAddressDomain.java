package isep.tabdd.ecommerce.item.domain.shoppingCart;

import isep.tabdd.ecommerce.item.dtos.order.AddressDto;
import lombok.Data;

@Data
public class DeliveryAddressDomain {

    private String country;

    private String city;

    private String street;

    private String postalCode;


    public AddressDto addressDto() {
        AddressDto addressDto = new AddressDto();
        addressDto.setCountry(this.country);
        addressDto.setCity(this.city);
        addressDto.setStreet(this.street);
        addressDto.setPostalCode(this.postalCode);
        return addressDto;
    }
}
