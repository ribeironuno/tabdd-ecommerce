package isep.tabdd.ecommerce.item.clients;

import isep.tabdd.ecommerce.item.config.InterceptorFeignConfig;
import isep.tabdd.ecommerce.item.dtos.order.CreateOrderDto;
import isep.tabdd.ecommerce.item.dtos.order.ValidateVoucherDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "OrderClient", url = "${order-service.url}", configuration = InterceptorFeignConfig.class)
public interface OrderServiceClient {

    @PostMapping(value = "/orders/create-order", consumes = MediaType.APPLICATION_JSON_VALUE)
    void createOrder(@RequestBody CreateOrderDto dto);

    @PostMapping(value = "/orders/validate-voucher", consumes = MediaType.APPLICATION_JSON_VALUE)
    Integer validateVoucher(@RequestBody ValidateVoucherDto dto);

}
