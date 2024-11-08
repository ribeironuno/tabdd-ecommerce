package isep.labdsof.ecoloop.analytics.services;

import isep.labdsof.ecoloop.analytics.domain.core.PageAnalytics;
import isep.labdsof.ecoloop.analytics.domain.core.SiteVisit;
import isep.labdsof.ecoloop.analytics.domain.helpers.Location;
import isep.labdsof.ecoloop.analytics.domain.helpers.YearVisitMetrics;
import isep.labdsof.ecoloop.analytics.dtos.LocationVisitCount;
import isep.labdsof.ecoloop.analytics.dtos.SiteVisitRequest;
import isep.labdsof.ecoloop.analytics.enums.PageAnalyticsEnum;
import isep.labdsof.ecoloop.analytics.repositories.page_analytics.PageAnalyticsRepository;
import isep.labdsof.ecoloop.analytics.repositories.visits.SiteVisitRepository;
import isep.labdsof.ecoloop.analytics.repositories.visits.YearVisitMetricsRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;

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

    public List<LocationVisitCount> getGeographicVisitCounts() {
        return siteVisitRepository.getVisitCountsByLocation();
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

    public YearVisitMetrics getYearMetrics(int year) {
        Optional<YearVisitMetrics> yearVisitMetricsOpt = yearVisitMetricsRepository.getTotalVisitsByYear(year);
        return yearVisitMetricsOpt.orElseGet(() -> YearVisitMetrics.builder()
                .year(year)
                .dayDates(new ArrayList<>())
                .todayVisits(0)
                .totalYearVisits(0)
                .dayDates(new ArrayList<>())
                .build());
    }

    public List<?> getPageVisitBetween(Date start, Date end, Pageable pageable, boolean byDay) {
        Calendar startCal = Calendar.getInstance();
        startCal.setTime(start);
        int startYear = startCal.get(Calendar.YEAR);

        Calendar endCal = Calendar.getInstance();
        endCal.setTime(end);
        int endYear = endCal.get(Calendar.YEAR);

        // If dates are in the same year, call the original method
        if (startYear == endYear) {
            if (byDay) {
                return yearVisitMetricsRepository.getDayVisitsRange(startYear, start, end, pageable);
            } else {
                return yearVisitMetricsRepository.getWeeklyVisitsRange(startYear, start, end, pageable);
            }
        }

        // If dates span multiple years, generate a list of years between them
        List<Integer> years = new ArrayList<>();
        for (int year = startYear; year <= endYear; year++) {
            years.add(year);
        }

        if (byDay) {
            return yearVisitMetricsRepository.getDayVisitsRange(years, start, end, pageable);
        } else {
            return yearVisitMetricsRepository.getWeeklyVisitsRange(years, start, end, pageable);
        }
    }
}
