package isep.tabdd.ecommerce.item.bootstrap;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import isep.tabdd.ecommerce.item.domain.item.ServiceDomain;
import isep.tabdd.ecommerce.item.domain.item.ReviewDomain;  // Assuming ReviewDomain is used for reviews
import isep.tabdd.ecommerce.item.repositories.items.ServiceRepository;
import isep.tabdd.ecommerce.item.repositories.items.ReviewRepository;  // Assuming you have a ReviewRepository for inserting reviews
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(2)
public class ServiceBootstrap implements CommandLineRunner {

    private final ServiceRepository serviceRepository;
    private final ReviewRepository reviewRepository;
    private final ObjectMapper objectMapper;

    public ServiceBootstrap(ServiceRepository serviceRepository, ReviewRepository reviewRepository, ObjectMapper objectMapper) {
        this.serviceRepository = serviceRepository;
        this.reviewRepository = reviewRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {
        ClassPathResource resource = new ClassPathResource("/bootstrap/services.json");

        List<ServiceDomain> servicesList = objectMapper.readValue(resource.getFile(),
                objectMapper.getTypeFactory().constructCollectionType(List.class, ServiceDomain.class));

        for (ServiceDomain service : servicesList) {
            List<ReviewDomain> reviews = service.getReviews();
            reviewRepository.saveAll(reviews);

            List<ReviewDomain> firstTenReviews = reviews.subList(0, Math.min(reviews.size(), 10));
            service.setReviews(firstTenReviews);

            serviceRepository.save(service);
        }

        this.objectMapper.setPropertyNamingStrategy(PropertyNamingStrategies.LOWER_CAMEL_CASE);
    }
}
