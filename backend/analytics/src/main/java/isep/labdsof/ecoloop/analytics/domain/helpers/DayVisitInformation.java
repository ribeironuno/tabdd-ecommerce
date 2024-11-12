package isep.labdsof.ecoloop.analytics.domain.helpers;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DayVisitInformation {

    private String date;

    private YearVisitMetrics.DayDate info;

}