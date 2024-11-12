package isep.tabdd.ecommerce.item.bootstrap;

import com.fasterxml.jackson.databind.ObjectMapper;
import isep.tabdd.ecommerce.item.domain.item.ProductDomain;
import isep.tabdd.ecommerce.item.domain.item.ServiceDomain;
import isep.tabdd.ecommerce.item.repositories.items.ServiceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ServiceBootstrap implements CommandLineRunner {

    private final ServiceRepository serviceRepository;
    private final ObjectMapper objectMapper;

    public ServiceBootstrap(ServiceRepository serviceRepository, ObjectMapper objectMapper) {
        this.serviceRepository = serviceRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {
        ClassPathResource resource = new ClassPathResource("/bootstrap/services.json");

        List<ServiceDomain> servicesList = objectMapper.readValue(resource.getFile(),
                objectMapper.getTypeFactory().constructCollectionType(List.class, ServiceDomain.class));
        serviceRepository.saveAll(servicesList);
    }
}
