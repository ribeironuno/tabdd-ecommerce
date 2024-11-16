package isep.taabd.ecommerce.customer.services;

import isep.labdsof.ecoloop.common.exceptions.NotFoundException;
import isep.taabd.ecommerce.customer.domain.*;
import isep.taabd.ecommerce.customer.dtos.CreateOrderDto;
import isep.taabd.ecommerce.customer.dtos.GetOrderDto;
import isep.taabd.ecommerce.customer.dtos.OrderIdentifiersDto;
import isep.taabd.ecommerce.customer.queryMapper.JoinOrderWithOrderLogWithOrderItem;
import isep.taabd.ecommerce.customer.repositories.CustomerRepository;
import isep.taabd.ecommerce.customer.repositories.OrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    private final CustomerRepository customerRepository;

    public OrderService(OrderRepository orderRepository, CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public void createOrder(CreateOrderDto orderDto) throws NotFoundException {
        if (orderDto.getVoucherId() != null) {
            verifyVoucher(orderDto.getVoucherId());
        }

        Customer c = this.customerRepository.getByAccountId(UUID.fromString(orderDto.getAccountId()))
                .orElseThrow(() -> new NotFoundException("customer not found"));

        Address deliveryAddress = new Address(
                orderDto.getDeliveryAddress().getCountry(),
                orderDto.getDeliveryAddress().getCity(),
                orderDto.getDeliveryAddress().getStreet(),
                orderDto.getDeliveryAddress().getPostalCode()
        );

        Order order = new Order(
                c.getId(),
                deliveryAddress,
                orderDto.getTotal(),
                orderDto.getDiscount(),
                orderDto.getShippingFee(),
                orderDto.getOrderItems()
                        .stream().map(o -> new OrderItem(UUID.fromString(o.getPublicId()), o.getName(), o.getQuantity(),
                                o.getUnitSalePrice())).toList()
        );

        System.out.println("ORDER: " + order.getPublicId());
        this.orderRepository.create(order);
        OrderIdentifiersDto ids = this.orderRepository.getIdByPublicId(order.getPublicId());

        for (OrderItem o : order.getItems()) {
            o.setOrderId(ids.getId());
            this.orderRepository.createOrderItem(o);
        }

        OrderLog log = new OrderLog(OrderLogAuthor.WAREHOUSE);
        this.orderRepository.createOrderLog(ids.getId(), log);
    }

    private void verifyVoucher(String voucherId) {

    }

    public GetOrderDto getOrderByOrderPublicId(String accountId, String orderPublicId) {

        var o = JoinOrderWithOrderLogWithOrderItem.convertToOrder(this.orderRepository.getOrderByPublicId(1));
        return null;
    }

    @Transactional
    public void createVoucher(long customerId, float value) {
        Voucher voucher = new Voucher(customerId, value);
        this.customerRepository.createVoucher(voucher);
    }
}
