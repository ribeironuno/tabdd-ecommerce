package isep.taabd.ecommerce.customer.queryMapper;

import isep.taabd.ecommerce.customer.domain.Order;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;


@Data
@AllArgsConstructor
public class JoinOrderWithOrderLogWithOrderItem {
    private long orderId;

    private long orderLogId;

    public static Order convertToOrder(List<JoinOrderWithOrderLogWithOrderItem> rows) {
        return null;
    }
}
