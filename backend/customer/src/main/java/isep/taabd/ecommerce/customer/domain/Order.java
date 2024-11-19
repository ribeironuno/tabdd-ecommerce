package isep.taabd.ecommerce.customer.domain;

import isep.taabd.ecommerce.customer.queryMapper.JoinOrderWithOrderLogWithOrderItem;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
@AllArgsConstructor
@NoArgsConstructor
@Data
@org.hibernate.annotations.NamedNativeQuery(
        name = "Order.getOrderByPublicIdAndCustomerId",
        query = """
                SELECT
                    o.ID AS orderId,
                    o.PUBLIC_ID AS orderPublicId,
                    o.CUSTOMER_ID AS orderCustomerId,
                    o.CREATED_AT As orderCreatedAt,
                    o.SHIPPING_CODE AS orderShippingCode,
                    o.VOUCHER_ID AS orderVoucherId,
                    o.TOTAL AS orderTotal,
                    o.DISCOUNT AS orderDiscount,
                    o.SHIPPING_FEE AS orderShippingFee,
                    o.STATUS As orderStatus,
                    o.COUNTRY AS orderCountry,
                    o.CITY AS orderCity,
                    o.STREET AS orderStreet,
                    o.POSTAL_CODE AS orderPostalCode,
                    ol.ID AS orderLogId
                FROM ORDERS o
                INNER JOIN ORDER_LOGS ol ON o.ID = oL.ORDER_ID
                WHERE o.customer_id = 1 AND o.public_id= '6C6DC9E6B4C1421FB4EEEA7E99824ED9'
                """,
        resultSetMapping = "GetOrderByPublicIdMapping")
@SqlResultSetMapping(
        name = "GetOrderByPublicIdMapping",
        classes = {
                @ConstructorResult(
                        targetClass = JoinOrderWithOrderLogWithOrderItem.class,
                        columns = {
                                @ColumnResult(name = "orderId"),
                                @ColumnResult(name = "orderPublicId"),
                                @ColumnResult(name = "orderCustomerId"),
                                @ColumnResult(name = "orderCreatedAt"),
                                @ColumnResult(name = "orderShippingCode"),
                                @ColumnResult(name = "orderVoucherId"),
//                                @ColumnResult(name = "orderTotal"),
//                                @ColumnResult(name = "orderDiscount"),
//                                @ColumnResult(name = "orderShippingFee")

                        }),
        })
public class Order {

    @Id
    private long id;

    private UUID publicId;

    private long customerId;

    private LocalDate createdAt;

    private String shippingCode;

    private String voucherId;

    private float total;

    private float discount;

    private float shippingFee;

    private OrderStatus status;

    @Transient
    private List<OrderItem> items;

    @Transient
    private List<OrderLog> orderLogs;

    private Address deliveryAddress;

    public Order(long customerId, Address deliveryAddress, float total, float discount, float shippingFee,
                 List<OrderItem> items) {

        this.publicId = UUID.randomUUID();
        this.customerId = customerId;
        this.deliveryAddress = deliveryAddress;
        this.createdAt = LocalDate.now();
        this.shippingCode = null;
        this.total = total;
        this.discount = discount;
        this.shippingFee = shippingFee;
        this.status = OrderStatus.ACCEPTED;
        this.items = items;
    }
}
