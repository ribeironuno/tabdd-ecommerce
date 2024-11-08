package isep.labdsof.ecoloop.analytics.repositories.visits;

import isep.labdsof.ecoloop.analytics.domain.helpers.YearVisitMetrics;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface YearVisitMetricsRepository extends MongoRepository<YearVisitMetrics, String>, YearVisitMetricsCustomRepository {

    @Aggregation(pipeline = {
            "{ '$match': { 'year': ?0 } }",
            "{ '$project': { 'totalYearVisits': 1, '_id': 0 } }"
    })
    Integer getTotalVisitsByYear(int year);

}
