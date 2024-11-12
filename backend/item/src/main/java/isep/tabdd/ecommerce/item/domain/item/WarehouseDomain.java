package isep.tabdd.ecommerce.item.domain.item;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "warehouses")
public class WarehouseDomain {

    @Id
    private String id;
    private int schemaVersion;
    private String code;
    private String name;
    private String address;
    private AddressDomain location;
    private int capacity;
}
