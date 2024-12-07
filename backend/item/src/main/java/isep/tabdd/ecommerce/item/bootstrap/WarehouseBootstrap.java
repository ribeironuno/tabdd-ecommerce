package isep.tabdd.ecommerce.item.bootstrap;

import com.fasterxml.jackson.databind.ObjectMapper;
import isep.tabdd.ecommerce.item.domain.item.WarehouseDomain;
import isep.tabdd.ecommerce.item.repositories.items.WarehouseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class WarehouseBootstrap implements CommandLineRunner {

    private final WarehouseRepository warehouseRepository;
    private final ObjectMapper objectMapper;

    public WarehouseBootstrap(WarehouseRepository warehouseRepository, ObjectMapper objectMapper) {
        this.warehouseRepository = warehouseRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {
        if (warehouseRepository.count() != 0) return;

        ClassPathResource resource = new ClassPathResource("/bootstrap/warehouses.json");

        List<WarehouseDomain> warehouseList = objectMapper.readValue(resource.getFile(),
                objectMapper.getTypeFactory().constructCollectionType(List.class, WarehouseDomain.class));

        warehouseRepository.saveAll(warehouseList);
    }
}
