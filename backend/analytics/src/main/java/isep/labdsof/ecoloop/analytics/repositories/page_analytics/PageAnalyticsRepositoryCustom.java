package isep.labdsof.ecoloop.analytics.repositories.page_analytics;

import isep.labdsof.ecoloop.analytics.repositories.visits.DailyPageVisitCount;

import java.util.List;

public interface PageAnalyticsRepositoryCustom {

    void incrementHelpButtonClicks(String page);

    void incrementUserAbandonment(String page);

    void incrementPageVisits(List<DailyPageVisitCount> dailyPageVisitCount);

}