package isep.labdsof.ecoloop.analytics.dtos;

import isep.labdsof.ecoloop.analytics.enums.PageAnalyticsEnum;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PageAnalyticsRequest {

    @NotNull
    @NotEmpty
    private String page;

    @NotNull
    private PageAnalyticsEnum action;

}
