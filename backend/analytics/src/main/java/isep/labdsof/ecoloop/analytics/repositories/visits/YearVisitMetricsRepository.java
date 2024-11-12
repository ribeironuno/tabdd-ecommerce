package isep.labdsof.ecoloop.analytics.repositories.visits;

import isep.labdsof.ecoloop.analytics.domain.helpers.DayVisitInformation;
import isep.labdsof.ecoloop.analytics.domain.helpers.YearVisitMetrics;
import isep.labdsof.ecoloop.analytics.domain.helpers.YearVisitMetrics.WeeklyVisit;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface YearVisitMetricsRepository extends MongoRepository<YearVisitMetrics, String>, YearVisitMetricsCustomRepository {

    @Query("{'_id' :  ?0}")
    Optional<YearVisitMetrics> getTotalVisitsByYear(int year);

    @Aggregation(pipeline = {
            "{ '$match': { '_id': ?0 } }",  // Match by year
            "{ '$unwind': { 'path': '$dayDates' } }",  // Unwind dayDates list entries
            "{ '$match': { 'dayDates.date': { '$gte': ?1, '$lte': ?2 } } }",  // Filter by date range on 'date' field inside each 'dayDates' entry
            "{ '$project': { " +
            "'date': '$dayDates.date', " +
            "'info': '$dayDates', " +
            "'_id': 0 " +
            "} }",  // Project the date and the entire 'dayDates' object
            "{ '$sort': { 'date': 1 } }",  // Sort by date in ascending order
            "{ '$skip': ?#{#pageable.offset} }",  // Apply pagination offset
            "{ '$limit': ?#{#pageable.pageSize} }"  // Apply pagination limit
    })
    List<DayVisitInformation> getDayVisitsRange(int year, Date startDate, Date endDate, Pageable pageable);

    @Aggregation(pipeline = {
            "{ '$match': { '_id': ?0 } }",  // Match by year
            "{ '$unwind': { 'path': '$weeklyVisits' } }",  // Unwind weeklyVisits list entries
            "{ '$match': { " +
            "'weeklyVisits.startDate': { '$lte': ?2 }, " +  // weeklyVisits starting within the range
            "'weeklyVisits.endDate': { '$gte': ?1 } " +
            "} }",
            "{ '$project': { " +
            "'weekNumber': '$weeklyVisits.weekNumber', " +
            "'startDate': '$weeklyVisits.startDate', " +
            "'endDate': '$weeklyVisits.endDate', " +
            "'visits': '$weeklyVisits.visits', " +
            "'_id': 0 " +
            "} }",  // Project the fields for WeeklyVisit only
            "{ '$sort': { 'weekNumber': 1 } }",  // Sort by week number in ascending order
            "{ '$skip': ?#{#pageable.offset} }",  // Apply pagination offset
            "{ '$limit': ?#{#pageable.pageSize} }"  // Apply pagination limit
    })
    List<WeeklyVisit> getWeeklyVisitsRange(int year, Date startDate, Date endDate, Pageable pageable);

    @Aggregation(pipeline = {
            "{ '$match': { '_id': { '$in': ?0 } } }",  // Match documents by list of years
            "{ '$unwind': { 'path': '$dayDates' } }",  // Unwind dayDates list entries
            "{ '$match': { 'dayDates.date': { '$gte': ?1, '$lte': ?2 } } }",  // Filter by date range on 'date' field inside each 'dayDates' entry
            "{ '$project': { " +
            "'date': '$dayDates.date', " +
            "'info': '$dayDates', " +
            "'_id': 0 " +
            "} }",  // Project the date and the entire 'dayDates' object
            "{ '$sort': { 'date': 1 } }",  // Sort by date in ascending order
            "{ '$skip': ?#{#pageable.offset} }",  // Apply pagination offset
            "{ '$limit': ?#{#pageable.pageSize} }"  // Apply pagination limit
    })
    List<DayVisitInformation> getDayVisitsRange(List<Integer> years, Date startDate, Date endDate, Pageable pageable);

    @Aggregation(pipeline = {
            "{ '$match': { '_id': { '$in': ?0 } } }",  // Match documents by list of years
            "{ '$unwind': { 'path': '$weeklyVisits' } }",  // Unwind weeklyVisits list entries
            "{ '$match': { " +
            "'weeklyVisits.startDate': { '$lte': ?2 }, " +  // Filter weeks by startDate range
            "'weeklyVisits.endDate': { '$gte': ?1 } " +
            "} }",
            "{ '$project': { " +
            "'weekNumber': '$weeklyVisits.weekNumber', " +
            "'startDate': '$weeklyVisits.startDate', " +
            "'endDate': '$weeklyVisits.endDate', " +
            "'visits': '$weeklyVisits.visits', " +
            "'_id': 0 " +
            "} }",  // Project fields for WeeklyVisit only
            "{ '$sort': { 'weekNumber': 1 } }",  // Sort by week number in ascending order
            "{ '$skip': ?#{#pageable.offset} }",  // Apply pagination offset
            "{ '$limit': ?#{#pageable.pageSize} }"  // Apply pagination limit
    })
    List<WeeklyVisit> getWeeklyVisitsRange(List<Integer> years, Date startDate, Date endDate, Pageable pageable);

}