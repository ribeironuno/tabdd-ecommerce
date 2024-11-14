package isep.tabdd.ecommerce.item.clients;

import isep.tabdd.ecommerce.item.domain.shoppingCart.ShoppingCartDomain;
import isep.tabdd.ecommerce.item.dtos.revolut.responses.OrderInfoRevolut;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "OrderClient", url = "${order-service.url}")
public interface OrderServiceClient {

    @PostMapping(value = "/api/orders", consumes = MediaType.APPLICATION_JSON_VALUE)
    void createOrder(@RequestBody ShoppingCartDomain shoppingCart);

}
