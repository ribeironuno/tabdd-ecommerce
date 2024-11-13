package isep.taabd.ecommerce.customer.dtos;

import lombok.Data;

@Data
public class LoginDto {

    private String email;

    private String password;

    private boolean privileged;
}
