package isep.tabdd.ecommerce.item.bootstrap;

import com.fasterxml.jackson.databind.ObjectMapper;
import isep.tabdd.ecommerce.item.domain.item.ReviewDomain;
import isep.tabdd.ecommerce.item.repositories.items.ReviewRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;

@Component
public class ReviewBootstrap implements CommandLineRunner {

    private final ReviewRepository reviewRepository;
    private final ObjectMapper objectMapper;

    public ReviewBootstrap(ReviewRepository reviewRepository, ObjectMapper objectMapper) {
        this.reviewRepository = reviewRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {
        File reviewsFile = new ClassPathResource("bootstrap/reviews.json").getFile();
        List<ReviewDomain> reviewsList = objectMapper.readValue(reviewsFile,
                objectMapper.getTypeFactory().constructCollectionType(List.class, ReviewDomain.class));

        reviewRepository.saveAll(reviewsList);
    }
}
