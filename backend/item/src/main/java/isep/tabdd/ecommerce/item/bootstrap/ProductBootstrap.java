package isep.tabdd.ecommerce.item.bootstrap;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import isep.tabdd.ecommerce.item.domain.item.ProductDomain;
import isep.tabdd.ecommerce.item.domain.item.ReviewDomain;  // Assuming ReviewDomain is your review model
import isep.tabdd.ecommerce.item.repositories.items.ProductRepository;
import isep.tabdd.ecommerce.item.repositories.items.ReviewRepository;  // Assuming this is your review repository
import isep.tabdd.ecommerce.item.repositories.items.ServiceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.domain.Sort;

import java.util.List;

@Component
@Order(1)
public class ProductBootstrap implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final ReviewRepository reviewRepository;
    private final ObjectMapper objectMapper;
    private final MongoTemplate mongoTemplate;
    private final ServiceRepository serviceRepository;


    public ProductBootstrap(ProductRepository productRepository, ReviewRepository reviewRepository,
                            ObjectMapper objectMapper, MongoTemplate mongoTemplate, ServiceRepository serviceRepository) {
        this.productRepository = productRepository;
        this.reviewRepository = reviewRepository;
        this.objectMapper = objectMapper;
        this.mongoTemplate = mongoTemplate;
        this.serviceRepository = serviceRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        this.objectMapper.setPropertyNamingStrategy(PropertyNamingStrategies.LOWER_CAMEL_CASE);
        System.out.println("product");
        if (productRepository.count() != 0) return;
        this.objectMapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);

        ClassPathResource resource = new ClassPathResource("/bootstrap/products.json");

        List<ProductDomain> productsList = objectMapper.readValue(resource.getFile(),
                objectMapper.getTypeFactory().constructCollectionType(List.class, ProductDomain.class));

        for (ProductDomain product : productsList) {
            List<ReviewDomain> reviews = product.getReviews();
            reviewRepository.saveAll(reviews);

            List<ReviewDomain> firstTenReviews = reviews.subList(0, Math.min(reviews.size(), 10));
            product.setReviews(firstTenReviews);

            productRepository.save(product);
        }
        System.out.println("product");

        mongoTemplate.indexOps("products").ensureIndex(new Index().on("ancestorCategories", Sort.Direction.ASC));

        mongoTemplate.indexOps("reviews").ensureIndex(new Index().on("itemId", Sort.Direction.ASC));

        ServiceBootstrap serviceBootstrap = new ServiceBootstrap(serviceRepository, reviewRepository, objectMapper);
        serviceBootstrap.run();
    }
}
