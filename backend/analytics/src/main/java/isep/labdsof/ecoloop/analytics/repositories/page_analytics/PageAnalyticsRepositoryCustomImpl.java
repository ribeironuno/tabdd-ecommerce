package isep.labdsof.ecoloop.analytics.repositories.page_analytics;

import isep.labdsof.ecoloop.analytics.domain.core.PageAnalytics;
import isep.labdsof.ecoloop.analytics.repositories.visits.DailyPageVisitCount;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PageAnalyticsRepositoryCustomImpl implements PageAnalyticsRepositoryCustom {

    private final MongoTemplate mongoTemplate;

    public PageAnalyticsRepositoryCustomImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public void incrementHelpButtonClicks(String page) {
        Query query = new Query();
        query.addCriteria(Criteria.where("page").is(page));

        Update update = new Update();
        update.inc("helpButtonClicks", 1);

        mongoTemplate.upsert(query, update, PageAnalytics.class);
    }

    @Override
    public void incrementUserAbandonment(String page) {
        Query query = new Query();
        query.addCriteria(Criteria.where("page").is(page));

        Update update = new Update();
        update.inc("userAbandonment", 1);

        mongoTemplate.upsert(query, update, PageAnalytics.class);
    }

    @Override
    public void incrementPageVisits(List<DailyPageVisitCount> dailyPageVisitCount) {
        for (DailyPageVisitCount visitCount : dailyPageVisitCount) {
            Query query = new Query();
            query.addCriteria(Criteria.where("page").is(visitCount.getPage()));

            Update update = new Update();
            update.inc("totalVisits", visitCount.getVisitCount());

            mongoTemplate.upsert(query, update, PageAnalytics.class);
        }
    }

}
