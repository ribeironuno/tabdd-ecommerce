package isep.taabd.ecommerce.customer.dtos;

import isep.taabd.ecommerce.customer.domain.Address;
import isep.taabd.ecommerce.customer.domain.OrderLogAuthor;
import isep.taabd.ecommerce.customer.domain.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderLogDto {

    private OrderLogAuthor author;

    private LocalDate createdAt;

    private OrderStatus status;

    private Address location;

    private String notes;
}
