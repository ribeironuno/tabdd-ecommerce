package isep.tabdd.ecommerce.item.repositories.items;

import isep.tabdd.ecommerce.item.domain.item.ProductDomain;
import isep.tabdd.ecommerce.item.domain.item.ServiceDomain;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ServiceRepository extends MongoRepository<ServiceDomain, String> {

    @Aggregation(pipeline = {
            "{ '$match': { } }",
    })
    List<ServiceDomain> getPaginatedServices(Pageable pageable);

    @Query("{ '_id': ?0 }")
    Optional<ServiceDomain> getServiceById(String serviceId);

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
    List<ServiceDomain> getBestSellingServices();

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
    List<ServiceDomain> getMostVotedServices();
}