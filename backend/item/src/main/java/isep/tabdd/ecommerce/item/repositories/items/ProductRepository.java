package isep.tabdd.ecommerce.item.repositories.items;

import isep.tabdd.ecommerce.item.domain.item.ProductDomain;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ProductRepository extends MongoRepository<ProductDomain, String> {

    @Query("{}")
    List<ProductDomain> getAllProducts();

    @Query("{ '_id': ?0 }")
    Optional<ProductDomain> getProductById(String productId);

    @Aggregation(pipeline = {
            "{ '$sort': { 'purchaseCounter': -1 } }",
            "{ '$project': { " +
                    "'_id': 1, " +
                    "'name': 1, " +
                    "'purchaseCounter': 1, " +
                    "'suppliersList': 1, " +
                    "} }",
            "{ '$limit': 5 }"
    })
    List<ProductDomain> getBestSellingProducts();

    @Query("{ '_id' : { $in : ?0 } } " )
    Set<ProductDomain> getProductsOfIdList(Set<String> productIds);

}

