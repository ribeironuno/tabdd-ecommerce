package isep.taabd.ecommerce.customer.dtos;

import lombok.Data;

@Data
public class _RegisterCustomerDto {

    private String vatNumber;

    private String name;

    private String email;

    private String password;

    private AddressDto address;
}
