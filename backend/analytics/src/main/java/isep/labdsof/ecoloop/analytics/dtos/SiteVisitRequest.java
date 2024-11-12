package isep.labdsof.ecoloop.analytics.dtos;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SiteVisitRequest {

    @NotNull
    @NotEmpty
    private String page;

    private double latitude;

    private double longitude;

}
