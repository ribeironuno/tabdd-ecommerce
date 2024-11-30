/*
package isep.tabdd.ecommerce.item.bootstrap;

import com.fasterxml.jackson.databind.ObjectMapper;
import isep.tabdd.ecommerce.item.domain.shoppingCart.ShoppingCartDomain;
import isep.tabdd.ecommerce.item.repositories.shoppingCarts.ShoppingCartRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ShoppingCartBootstrap implements CommandLineRunner {

    private final ShoppingCartRepository shoppingCartRepository;
    private final ObjectMapper objectMapper;

    public ShoppingCartBootstrap(ShoppingCartRepository shoppingCartRepository, ObjectMapper objectMapper) {
        this.shoppingCartRepository = shoppingCartRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {
        ClassPathResource resource = new ClassPathResource("/bootstrap/shoppingCarts.json");

        List<ShoppingCartDomain> shoppingCartList = objectMapper.readValue(resource.getFile(),
                objectMapper.getTypeFactory().constructCollectionType(List.class, ShoppingCartDomain.class));

        shoppingCartRepository.saveAll(shoppingCartList);
    }
}
*/
