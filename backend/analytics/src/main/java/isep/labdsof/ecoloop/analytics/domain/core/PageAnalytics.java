package isep.labdsof.ecoloop.analytics.domain.core;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.annotation.Id;

@Data
@Builder
@Document(collection = "page-analytics-collection")
public class PageAnalytics {

    @Id
    private String page;

    private Integer helpButtonClicks;

    private Integer userAbandonment;

    private Integer totalVisits;

}