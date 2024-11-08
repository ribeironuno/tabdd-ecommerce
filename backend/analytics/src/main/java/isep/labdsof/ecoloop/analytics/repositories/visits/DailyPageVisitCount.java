package isep.labdsof.ecoloop.analytics.repositories.visits;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DailyPageVisitCount {

    private String page;

    private int visitCount;

}