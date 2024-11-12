package isep.tabdd.ecommerce.item.repositories.items;

import isep.tabdd.ecommerce.item.domain.item.WarehouseDomain;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface WarehouseRepository extends MongoRepository<WarehouseDomain, String> {

}
