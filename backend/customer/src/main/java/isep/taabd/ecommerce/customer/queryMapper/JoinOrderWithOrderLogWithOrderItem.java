package isep.taabd.ecommerce.customer.queryMapper;

import isep.taabd.ecommerce.customer.domain.Order;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;


@Data
public class JoinOrderWithOrderLogWithOrderItem {
    private long orderId;

    private byte[] orderPublicId;

    private long orderCustomerId;

    private Timestamp orderCreatedAt;

    private String orderShippingCode;

    private long orderVoucherId;

    private float orderTotal;

    private float orderDiscount;

    private float orderShippingFee;

    //private long orderLogId;

    public JoinOrderWithOrderLogWithOrderItem(long orderId, byte[] publicId, long customerId, Timestamp orderCreatedAt,
                                              String orderShippingCode, long orderVoucherId) {
        this.orderId = orderId;
        this.orderPublicId = publicId;
        this.orderCustomerId = customerId;
        this.orderCreatedAt = orderCreatedAt;
        this.orderShippingCode = orderShippingCode;
        this.orderVoucherId = orderVoucherId;
    }

    public static Order convertToOrder(List<JoinOrderWithOrderLogWithOrderItem> rows) {
        return null;
    }
}
