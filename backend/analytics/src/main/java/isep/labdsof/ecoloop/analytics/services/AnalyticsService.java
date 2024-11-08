package isep.labdsof.ecoloop.analytics.services;

import isep.labdsof.ecoloop.analytics.domain.core.PageAnalytics;
import isep.labdsof.ecoloop.analytics.domain.core.SiteVisit;
import isep.labdsof.ecoloop.analytics.domain.helpers.Location;
import isep.labdsof.ecoloop.analytics.dtos.SiteVisitRequest;
import isep.labdsof.ecoloop.analytics.enums.PageAnalyticsEnum;
import isep.labdsof.ecoloop.analytics.repositories.page_analytics.PageAnalyticsRepository;
import isep.labdsof.ecoloop.analytics.repositories.visits.SiteVisitRepository;
import isep.labdsof.ecoloop.analytics.repositories.visits.YearVisitMetricsRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
public class AnalyticsService {

    private final SiteVisitRepository siteVisitRepository;

    private final PageAnalyticsRepository pageAnalyticsRepository;

    private final YearVisitMetricsRepository yearVisitMetricsRepository;

    public AnalyticsService(
            SiteVisitRepository siteVisitRepository,
            PageAnalyticsRepository pageAnalyticsCollection,
            YearVisitMetricsRepository yearVisitMetricsRepository
    ) {
        this.siteVisitRepository = siteVisitRepository;
        this.pageAnalyticsRepository = pageAnalyticsCollection;
        this.yearVisitMetricsRepository = yearVisitMetricsRepository;
    }

    public void insertVisit(SiteVisitRequest request) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());

        SiteVisit siteVisit = SiteVisit.builder()
                .day(calendar.get(Calendar.DAY_OF_MONTH))
                .month(calendar.get(Calendar.MONTH) + 1)
                .year(calendar.get(Calendar.YEAR))
                .location(Location.builder()
                        .type("point")
                        .coordinates(new double[]{request.getLatitude(), request.getLongitude()})
                        .build())
                .page(request.getPage())
                .date(calendar.getTime())
                .build();

        siteVisitRepository.save(siteVisit);
        yearVisitMetricsRepository.incTodayVisit();
    }

    public void insertPageAnalytic(String page, PageAnalyticsEnum pageAnalyticsEnum) {
        if (pageAnalyticsEnum == PageAnalyticsEnum.HELP_BUTTON_CLICK) {
            pageAnalyticsRepository.incrementHelpButtonClicks(page);
        } else {
            pageAnalyticsRepository.incrementUserAbandonment(page);
        }
    }

    public List<PageAnalytics> getTopPagesByUserAbandonment(Pageable pageable) {
        return pageAnalyticsRepository.findTopPagesByUserAbandonment(pageable);
    }

    public List<PageAnalytics> getTopPagesByHelpButtonClicks(Pageable pageable) {
        return pageAnalyticsRepository.findTopPagesByHelpButtonClicks(pageable);
    }

    public List<PageAnalytics> getTopPagesByTotalVisits(Pageable pageable) {
        return pageAnalyticsRepository.findTopPagesByTotalVisits(pageable);
    }

}
