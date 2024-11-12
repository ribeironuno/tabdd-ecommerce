package isep.tabdd.ecommerce.item.domain.item;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "reviews")
public class ReviewDomain {

    @Id
    private String id;
    private int schemaVersion;
    private String itemId;
    private String itemType;
    private String accountId;
    private int rating;
    private String comment;
}
