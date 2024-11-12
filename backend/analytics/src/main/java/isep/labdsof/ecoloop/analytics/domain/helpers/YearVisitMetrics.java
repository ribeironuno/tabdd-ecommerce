package isep.labdsof.ecoloop.analytics.domain.helpers;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.List;

@Data
@Builder
@Document(collection = "year-visit-metrics")
public class YearVisitMetrics {

    @Id
    private int year;

    private int todayVisits;

    private int totalYearVisits;

    private List<DayDate> dayDates;

    private List<WeeklyVisit> weeklyVisits;

    @Data
    @AllArgsConstructor
    @Builder
    public static class WeeklyVisit {
        private Date startDate;
        private Date endDate;
        private int weekNumber;
        private int visits;
    }

    @Data
    @AllArgsConstructor
    @Builder
    public static class DayDate {
        private Date date;
        private int dayNumber;
        private int visits;
    }

}