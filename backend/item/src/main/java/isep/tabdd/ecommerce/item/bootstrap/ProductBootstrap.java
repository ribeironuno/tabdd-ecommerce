package isep.tabdd.ecommerce.item.bootstrap;

import com.fasterxml.jackson.databind.ObjectMapper;
import isep.tabdd.ecommerce.item.domain.item.ProductDomain;
import isep.tabdd.ecommerce.item.repositories.items.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.domain.Sort;

import java.util.List;

@Component
public class ProductBootstrap implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper;
    private final MongoTemplate mongoTemplate;

    public ProductBootstrap(ProductRepository productRepository, ObjectMapper objectMapper, MongoTemplate mongoTemplate) {
        this.productRepository = productRepository;
        this.objectMapper = objectMapper;
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void run(String... args) throws Exception {
        ClassPathResource resource = new ClassPathResource("/bootstrap/products.json");

        List<ProductDomain> productsList = objectMapper.readValue(resource.getFile(),
                objectMapper.getTypeFactory().constructCollectionType(List.class, ProductDomain.class));

        productRepository.saveAll(productsList);

        mongoTemplate.indexOps("products").ensureIndex(new Index().on("ancestorCategories", Sort.Direction.ASC));
    }
}
