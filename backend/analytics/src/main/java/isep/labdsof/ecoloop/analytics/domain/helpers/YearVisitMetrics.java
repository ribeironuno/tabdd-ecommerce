package isep.labdsof.ecoloop.analytics.domain.helpers;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.Map;

@Data
@Builder
@Document(collection = "year-visit-metrics")
public class YearVisitMetrics {

    @Id
    private int year;

    private int todayVisits;

    private int totalYearVisits;

    private Map<Date, Integer> dailyVisits; // e.g., "2024-01-01" -> 1023 visits

}