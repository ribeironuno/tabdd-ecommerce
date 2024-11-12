package isep.tabdd.ecommerce.item.domain.item;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@EqualsAndHashCode(callSuper = true)
@Document(collection = "services")
public class ServiceDomain extends ItemDomain {

    private int maxExecHours;
    private int duration;
    private String employee;
}
