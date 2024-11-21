package isep.tabdd.ecommerce.item.repositories.items;

import isep.tabdd.ecommerce.item.domain.item.ReviewDomain;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface ReviewRepository extends MongoRepository<ReviewDomain, String> {

    @Query("{ 'itemId': ?0}")
    List<ReviewDomain> getAllReviewsByProductId(String productId);

    @Query("{ 'itemId': ?0}")
    List<ReviewDomain> getAllReviewsByServiceId(String serviceId);
}
