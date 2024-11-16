package isep.tabdd.ecommerce.item.clients;

import isep.tabdd.ecommerce.item.config.InterceptorFeignConfig;
import isep.tabdd.ecommerce.item.dtos.order.CreateOrderDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "OrderClient", url = "${order-service.url}", configuration = InterceptorFeignConfig.class)
public interface OrderServiceClient {

    @PostMapping(value = "/order/create-order", consumes = MediaType.APPLICATION_JSON_VALUE)
    void createOrder(@RequestBody CreateOrderDto shoppingCart);

}
