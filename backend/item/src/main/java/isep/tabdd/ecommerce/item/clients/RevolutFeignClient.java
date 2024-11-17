package isep.tabdd.ecommerce.item.clients;

import isep.tabdd.ecommerce.item.config.InterceptorFeignConfig;
import isep.tabdd.ecommerce.item.dtos.revolut.requests.CreateOrderRevolut;
import isep.tabdd.ecommerce.item.dtos.revolut.responses.CancelOrderRevolut;
import isep.tabdd.ecommerce.item.dtos.revolut.responses.OrderInfoRevolut;
import isep.tabdd.ecommerce.item.dtos.revolut.responses.RefundOrderRevolut;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "RevolutClient", url = "${revolut.url}", configuration = InterceptorFeignConfig.class)
public interface RevolutFeignClient {

    @PostMapping(value = "/api/orders", consumes = MediaType.APPLICATION_JSON_VALUE)
    OrderInfoRevolut createOrder(@RequestBody CreateOrderRevolut request);

    @GetMapping(value = "/api/orders/{orderId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    OrderInfoRevolut getOrder(@PathVariable("orderId") String orderId);

    @PostMapping(value = "/api/orders/{orderId}/capture", consumes = MediaType.APPLICATION_JSON_VALUE)
    OrderInfoRevolut captureOrder(@PathVariable("orderId") String orderId, @RequestBody Map<String, Integer> request);

    @PostMapping(value = "/api/1.0/orders/{orderId}/cancel", consumes = MediaType.APPLICATION_JSON_VALUE)
    CancelOrderRevolut cancelOrder(@PathVariable("orderId") String orderId);

    @PostMapping(value = "/api/1.0/orders/{order_id}/refund", consumes = MediaType.APPLICATION_JSON_VALUE)
    RefundOrderRevolut refundOrder(@PathVariable("order_id") String orderId, @RequestBody RefundOrderRevolut request);

}
