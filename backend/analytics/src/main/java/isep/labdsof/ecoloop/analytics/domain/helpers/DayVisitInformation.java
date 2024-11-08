package isep.labdsof.ecoloop.analytics.domain.helpers;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DayVisitInformation {

    private int week;

    private String start;

    private String end;

    private int count;

}