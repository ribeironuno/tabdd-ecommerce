package isep.labdsof.ecoloop.analytics.services;

import isep.labdsof.ecoloop.analytics.repositories.page_analytics.PageAnalyticsRepository;
import isep.labdsof.ecoloop.analytics.repositories.visits.DailyPageVisitCount;
import isep.labdsof.ecoloop.analytics.repositories.visits.SiteVisitRepository;
import isep.labdsof.ecoloop.analytics.repositories.visits.YearVisitMetricsRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AnalyticsBackgroundService {

    private final SiteVisitRepository siteVisitRepository;

    private final PageAnalyticsRepository pageAnalyticsRepository;

    private final YearVisitMetricsRepository yearVisitMetricsRepository;

    public AnalyticsBackgroundService(
            SiteVisitRepository siteVisitRepository,
            PageAnalyticsRepository pageAnalyticsCollection,
            YearVisitMetricsRepository yearVisitMetricsRepository
    ) {
        this.siteVisitRepository = siteVisitRepository;
        this.pageAnalyticsRepository = pageAnalyticsCollection;
        this.yearVisitMetricsRepository = yearVisitMetricsRepository;
    }

    @Scheduled(cron = "* * 0 * * ?") // every day at 00h00
    public void computeDayVisits() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        // Calls the collection where it has all the visits
        List<DailyPageVisitCount> computedDailyVisits = siteVisitRepository.countVisitsByPageForDay(year, month, day);

        // Gets the number of daily visits
        int totalDayVisits = computedDailyVisits.stream().mapToInt(DailyPageVisitCount::getVisitCount).sum();

        // Register the new day of visits
        yearVisitMetricsRepository.registerNewDay(year, month, day, totalDayVisits);

        // Increment the number of visits on the page's analytics with the today's visits
        pageAnalyticsRepository.incrementPageVisits(computedDailyVisits);
    }

}
