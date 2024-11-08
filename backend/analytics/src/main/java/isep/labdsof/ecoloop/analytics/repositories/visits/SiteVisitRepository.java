package isep.labdsof.ecoloop.analytics.repositories.visits;

import isep.labdsof.ecoloop.analytics.domain.core.SiteVisit;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

@Document("siteVisitCollection")
public interface SiteVisitRepository extends MongoRepository<SiteVisit, String> {

    /**
     * Aggregation query to get the number of visits grouped by page for a specific day.
     *
     * @param year  the year of the visits
     * @param month the month of the visits
     * @param day   the day of the visits
     * @return List of DailyVisitCount with page and visitCount
     */
    @Aggregation(pipeline = {
            "{ '$match': { 'year': ?0, 'month': ?1, 'day': ?2 } }",
            "{ '$group': { '_id': '$page', 'visitCount': { '$sum': 1 } } }",
            "{ '$project': { 'page': '$_id', 'visitCount': 1, '_id': 0 } }"
    })
    List<DailyPageVisitCount> countVisitsByPageForDay(int year, int month, int day);

}
