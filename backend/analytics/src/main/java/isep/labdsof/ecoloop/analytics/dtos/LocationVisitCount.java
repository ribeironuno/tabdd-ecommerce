package isep.labdsof.ecoloop.analytics.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LocationVisitCount {

    private int visitCount;

    private double[] location;  // Coordinates [latitude, longitude]

}