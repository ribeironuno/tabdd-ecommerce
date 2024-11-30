package isep.tabdd.ecommerce.item.repositories.items;

import isep.tabdd.ecommerce.item.domain.item.ProductDomain;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends MongoRepository<ProductDomain, String> {

    @Aggregation(pipeline = {
            "{ '$match': { } }",
    })
    List<ProductDomain> getPaginatedProducts(Pageable pageable);

    @Query("{ '_id': ?0 }")
    Optional<ProductDomain> getProductById(String productId);

    @Query("{ 'ancestorCategories': ?0 }")
    List<ProductDomain> getProductsByCategory(String category, Pageable pageable);

    @Query("{ '_id' : { $in : ?0 } }")
    List<ProductDomain> getProductByIdList(List<String> productsId);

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

    @Aggregation(pipeline = {
            "{ '$sort': { 'numReviews': -1 } }",
            "{ '$project': { " +
                    "'_id': 1, " +
                    "'name': 1, " +
                    "'numReviews': 1, " +
                    "'suppliersList': 1, " +
                    "} }",
            "{ '$limit': 5 }"
    })
    List<ProductDomain> getMostVotedProducts();
}

