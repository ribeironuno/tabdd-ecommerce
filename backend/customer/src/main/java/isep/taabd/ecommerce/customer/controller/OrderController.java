package isep.taabd.ecommerce.customer.controller;

import isep.labdsof.ecoloop.common.exceptions.NotFoundException;
import isep.taabd.ecommerce.customer.dtos.CreateOrderDto;
import isep.taabd.ecommerce.customer.dtos.GetOrderDto;
import isep.taabd.ecommerce.customer.services.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping(value = "/{accountId}/{orderPublicId}")
    public ResponseEntity<GetOrderDto> getOrder(@PathVariable String accountId, @PathVariable String orderPublicId) {
        GetOrderDto order =  this.orderService.getOrderByOrderPublicId(accountId, orderPublicId);
        return ResponseEntity.ok().body(order);
    }

    /**
     * This is a test endpoint and the service must be invoked via cronjob
     */
    @PostMapping(value = "test-create-voucher")
    public ResponseEntity<Void> createVoucher() {
        this.orderService.createVoucher(1, 100);
        return ResponseEntity.ok().build();
    }
}
