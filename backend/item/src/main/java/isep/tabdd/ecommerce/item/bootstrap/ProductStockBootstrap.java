/*
package isep.tabdd.ecommerce.item.bootstrap;

import com.fasterxml.jackson.databind.ObjectMapper;
import isep.tabdd.ecommerce.item.domain.item.WarehouseProductStock;
import isep.tabdd.ecommerce.item.repositories.items.WarehouseProductStockRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProductStockBootstrap implements CommandLineRunner {

    private final WarehouseProductStockRepository warehouseProductStockRepo;
    private final ObjectMapper objectMapper;

    public ProductStockBootstrap(WarehouseProductStockRepository warehouseProductStock, ObjectMapper objectMapper) {
        this.warehouseProductStockRepo = warehouseProductStock;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {
        if (warehouseProductStockRepo.count() != 0){
            return;
        }

        ClassPathResource resource = new ClassPathResource("/bootstrap/productstock.json");

        List<WarehouseProductStock> productStocks = objectMapper.readValue(resource.getFile(),
                objectMapper.getTypeFactory().constructCollectionType(List.class, WarehouseProductStock.class));

        for (WarehouseProductStock productStock : productStocks) {
            warehouseProductStockRepo.create(productStock);
        }

    }
}
*/
