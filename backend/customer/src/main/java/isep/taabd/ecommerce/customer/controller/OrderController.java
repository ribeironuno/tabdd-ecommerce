package isep.taabd.ecommerce.customer.controller;

import isep.labdsof.ecoloop.common.exceptions.NotFoundException;
import isep.taabd.ecommerce.customer.dtos.CreateOrderDto;
import isep.taabd.ecommerce.customer.services.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller()
@RequestMapping(value = "/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping(value = "/stripe-webhook")
    public ResponseEntity<Void> createOrder(@RequestBody CreateOrderDto orderDto) throws NotFoundException {
        this.orderService.createOrder(orderDto);
        return ResponseEntity.ok().build();
    }

    @PostMapping(value = "test-create-voucher")
    public ResponseEntity<Void> createVoucher() {
        this.orderService.createVoucher(1, 100);
        return ResponseEntity.ok().build();
    }
}
