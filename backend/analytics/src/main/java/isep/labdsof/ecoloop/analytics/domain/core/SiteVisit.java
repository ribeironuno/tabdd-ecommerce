package isep.labdsof.ecoloop.analytics.domain.core;

import isep.labdsof.ecoloop.analytics.domain.helpers.Location;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Data
@Builder
@Document(collection = "site-visit-collection")
public class SiteVisit {

    @Id
    private String id;

    private int year;
    private int month;
    private int day;
    private Date date;

    private String page;

    @GeoSpatialIndexed
    private Location location;

}
