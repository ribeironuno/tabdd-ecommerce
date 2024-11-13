package isep.taabd.ecommerce.customer.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class OrderIdentifiersDto {
    
    private long id;

    private UUID publicId;
}
