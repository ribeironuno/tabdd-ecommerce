package isep.labdsof.ecoloop.analytics.repositories.visits;

import isep.labdsof.ecoloop.analytics.domain.core.SiteVisit;
import isep.labdsof.ecoloop.analytics.dtos.LocationVisitCount;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

@Document("siteVisitCollection")
public interface SiteVisitRepository extends MongoRepository<SiteVisit, String> {

    @Aggregation(pipeline = {
            "{ '$match': { 'year': ?0, 'month': ?1, 'day': ?2 } }",  // Match by year, month, and day
            "{ '$group': { " +
            "    '_id': '$page', " +
            "    'visitCount': { '$sum': 1 } " +
            "} }",  // Group by page and count visits
            "{ '$project': { " +
            "    'page': '$_id', " +
            "    'visitCount': 1, " +
            "    '_id': 0 " +
            "} }"  // Project page and visit count, exclude _id
    })
    List<DailyPageVisitCount> countVisitsByPageForDay(int year, int month, int day);

    @Aggregation(pipeline = {
            "{ '$group': { " +
            "    '_id': '$location.coordinates', " +
            "    'visitCount': { '$sum': 1 } " +
            "} }",  // Group by location coordinates and count visits
            "{ '$project': { " +
            "    'location': '$_id', " +
            "    'visitCount': 1, " +
            "    '_id': 0 " +
            "} }"  // Project location and visit count, exclude _id
    })
    List<LocationVisitCount> getVisitCountsByLocation();

}