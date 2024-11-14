package isep.tabdd.ecommerce.item.services;

import isep.tabdd.ecommerce.item.domain.shoppingCart.ShoppingCartDomain;
import isep.tabdd.ecommerce.item.dtos.revolut.enums.RevolutWebhookEvent;
import isep.tabdd.ecommerce.item.repositories.shoppingCarts.ShoppingCartRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class BackgroundService {

    private final ShoppingCartRepository shoppingCartRepository;
    private final ShoppingCartService shoppingCartService;

    public BackgroundService(ShoppingCartRepository shoppingCartRepository, ShoppingCartService shoppingCartService) {
        this.shoppingCartRepository = shoppingCartRepository;
        this.shoppingCartService = shoppingCartService;
    }

    @Scheduled(cron = " */30 * * * * *") // every 30 seconds
    public void checkExpiredCheckouts() {
        long currentTimeMillis = System.currentTimeMillis();
        List<ShoppingCartDomain> list = shoppingCartRepository.findExpiredShoppingCarts(currentTimeMillis);
        log.info("Received {} shopping carts expired", list.size());
        for (var shoppingCart : list) {
            shoppingCartService.handleWebhook(shoppingCart.getId(), RevolutWebhookEvent.ORDER_CANCELLED);
        }
    }

}
