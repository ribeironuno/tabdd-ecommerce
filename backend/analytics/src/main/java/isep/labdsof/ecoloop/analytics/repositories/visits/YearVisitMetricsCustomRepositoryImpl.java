package isep.labdsof.ecoloop.analytics.repositories.visits;

import isep.labdsof.ecoloop.analytics.domain.helpers.YearVisitMetrics;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.util.Calendar;
import java.util.Date;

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
    public void registerNewDay(int year, int month, int day, int todayVisits) {
        Query query = new Query();
        query.addCriteria(Criteria.where("_id").is(year));

        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month - 1, day, 0, 0, 0);
        Date date = calendar.getTime();
        int dayOfYear = calendar.get(Calendar.DAY_OF_YEAR);

        Update update = new Update();

        // Create the DayDate object for the day
        YearVisitMetrics.DayDate dayDate = new YearVisitMetrics.DayDate(date, dayOfYear, todayVisits);

        // Update or insert into dayDates list
        update.push("dayDates", dayDate); // push the new day date into the list

        // Reset `todayVisits` and increment `totalYearVisits`
        update.set("todayVisits", 0);
        update.inc("totalYearVisits", todayVisits);

        // Determine the week details
        int weekOfYear = calendar.get(Calendar.WEEK_OF_YEAR);
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        Date weekStartDate = calendar.getTime();
        calendar.add(Calendar.DAY_OF_WEEK, 6);
        Date weekEndDate = calendar.getTime();

        // Create the WeeklyVisit object for the week
        YearVisitMetrics.WeeklyVisit weeklyVisit = new YearVisitMetrics.WeeklyVisit(weekStartDate, weekEndDate, weekOfYear, todayVisits);

        // Update or insert into weeklyVisits list
        update.push("weeklyVisits", weeklyVisit); // push the new weekly visit into the list

        // Perform the update (insert or update)
        mongoTemplate.upsert(query, update, YearVisitMetrics.class);
    }
}
