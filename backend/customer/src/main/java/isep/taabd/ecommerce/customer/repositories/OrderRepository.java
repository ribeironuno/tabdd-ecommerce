package isep.taabd.ecommerce.customer.repositories;

import isep.taabd.ecommerce.customer.domain.Order;
import isep.taabd.ecommerce.customer.domain.OrderItem;
import isep.taabd.ecommerce.customer.domain.OrderLog;
import isep.taabd.ecommerce.customer.dtos.OrderIdentifiersDto;
import isep.taabd.ecommerce.customer.queryMapper.JoinOrderWithOrderLogWithOrderItem;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Modifying
    @Transactional
    @Query(value = """
            BEGIN
                INSERT INTO orders (
                    id,
                    public_id,
                    customer_id,
                    created_at,
                    shipping_code,
                    total,
                    discount,
                    shipping_fee,
                    status,
                    country,
                    city,
                    street,
                    postal_code
                )
                VALUES (
                    ORDERS_SEQ.nextval,
                    :#{#order.publicId},
                    :#{#order.customerId},
                    :#{#order.createdAt},
                    :#{#order.shippingCode},
                    :#{#order.total},
                    :#{#order.discount},
                    :#{#order.shippingFee},
                    :#{#order.status},
                    :#{#order.deliveryAddress.country},
                    :#{#order.deliveryAddress.city},
                    :#{#order.deliveryAddress.street},
                    :#{#order.deliveryAddress.postalCode}
                );
            END;
            """, nativeQuery = true)
    void create(Order order);

    @Modifying
    @Transactional
    @Query(value = """
            BEGIN
                INSERT INTO order_items (
                    id,
                    public_id,
                    order_id,
                    name,
                    quantity,
                    unit_sale_price
                )
                VALUES (
                    order_items_seq.NEXTVAL,
                    :#{#orderItem.publicId},
                    :#{#orderItem.orderId},
                    :#{#orderItem.name},
                    :#{#orderItem.quantity},
                    :#{#orderItem.unitSalePrice}
                );
            END;
            """, nativeQuery = true)
    void createOrderItem(OrderItem orderItem);

    @Query(value = """
            SELECT new isep.taabd.ecommerce.customer.dtos.OrderIdentifiersDto(
                o.id,
                o.publicId
            )
            FROM Order o
            WHERE o.publicId = :publicId
            """)
    OrderIdentifiersDto getIdByPublicId(UUID publicId);

    @Modifying
    @Transactional
    @Query(value = """
            BEGIN
                INSERT INTO order_logs(
                    id,
                    order_id,
                    created_at,
                    author,
                    order_status,
                    notes,
                    country,
                    city,
                    street,
                    postal_code
                )
                VALUES (
                    order_logs_seq.NEXTVAL,:orderId,
                    :#{#orderLog.createdAt},
                    :#{#orderLog.author},
                    :#{#orderLog.status},
                    :#{#orderLog.notes},
                    :#{#orderLog.location != null ? orderLog.location.country : null},
                    :#{#orderLog.location != null ? orderLog.location.city : null},
                    :#{#orderLog.location != null ? orderLog.location.street : null},
                    :#{#orderLog.location != null ? orderLog.location.postalCode : null}
                );
            END;
            """, nativeQuery = true)
    void createOrderLog(long orderId, OrderLog orderLog);

    @Query(nativeQuery = true)
    List<JoinOrderWithOrderLogWithOrderItem> getOrderByPublicIdAndCustomerId(UUID publicId, long customerId);
}
