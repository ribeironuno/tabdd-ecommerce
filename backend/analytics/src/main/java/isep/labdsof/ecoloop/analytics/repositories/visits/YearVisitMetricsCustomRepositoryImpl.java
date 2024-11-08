package isep.labdsof.ecoloop.analytics.repositories.visits;

import isep.labdsof.ecoloop.analytics.domain.helpers.YearVisitMetrics;
import isep.labdsof.ecoloop.common.utils.DateUtils;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.util.Calendar;
import java.util.Date;
import java.util.Map;

@Repository
public class YearVisitMetricsCustomRepositoryImpl implements YearVisitMetricsCustomRepository {

    private final MongoTemplate mongoTemplate;

    public YearVisitMetricsCustomRepositoryImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void incTodayVisit() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());

        Query query = new Query();
        query.addCriteria(Criteria.where("year").is(calendar.get(Calendar.YEAR)));

        Update update = new Update();
        update.inc("todayVisits", 1);

        mongoTemplate.upsert(query, update, YearVisitMetrics.class);
    }

    @Override
    public void registerNewDay(int year, int month, int day, int totalVisits) {
        Query query = new Query();
        query.addCriteria(Criteria.where("_id").is(year));

        Update update = new Update();
        update.set(year + "-" + month + "-" + day, totalVisits);
        update.set("todayVisits", 0);
        update.inc("totalYearVisits", totalVisits);

        mongoTemplate.upsert(query, update, YearVisitMetrics.class);
    }
}
