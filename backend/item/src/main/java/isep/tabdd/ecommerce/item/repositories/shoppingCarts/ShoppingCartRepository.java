package isep.tabdd.ecommerce.item.repositories.shoppingCarts;

import isep.tabdd.ecommerce.item.domain.shoppingCart.ShoppingCartDomain;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ShoppingCartRepository extends MongoRepository<ShoppingCartDomain, String> {

    @Query("{}")
    List<ShoppingCartDomain> getAll();

    @Query("{ '_id': ?0 }")
    Optional<ShoppingCartDomain> findCartById(String customerId);

    @Query("{ 'customerId': ?0 }")
    Optional<ShoppingCartDomain> findCartByCustomerId(String customerId);

    @Query("{ 'checkout.expiresAt': { $lt: ?0 } }")
    List<ShoppingCartDomain> findExpiredShoppingCarts(long currentTimeMillis);

}
