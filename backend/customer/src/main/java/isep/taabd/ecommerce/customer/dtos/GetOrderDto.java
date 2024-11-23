package isep.taabd.ecommerce.customer.dtos;

import isep.taabd.ecommerce.customer.domain.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetOrderDto {

    private String publicId;

    private LocalDate createdAt;

    private String shippingCode;

    private String voucherPublicId;

    private float total;

    private float discount;

    private float shippingFee;

    private OrderStatus status;

    private AddressDto deliveryAddress;

    private List<OrderLogDto> orderLogs;
}
