package isep.labdsof.ecoloop.analytics.controllers;

import isep.labdsof.ecoloop.analytics.domain.core.PageAnalytics;
import isep.labdsof.ecoloop.analytics.domain.helpers.YearVisitMetrics;
import isep.labdsof.ecoloop.analytics.dtos.LocationVisitCount;
import isep.labdsof.ecoloop.analytics.dtos.PageAnalyticsRequest;
import isep.labdsof.ecoloop.analytics.dtos.SiteVisitRequest;
import isep.labdsof.ecoloop.analytics.services.AnalyticsBackgroundService;
import isep.labdsof.ecoloop.analytics.services.AnalyticsService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    private final AnalyticsBackgroundService analyticsBackgroundService;

    public AnalyticsController(AnalyticsService analyticsService, AnalyticsBackgroundService analyticsBackgroundService) {
        this.analyticsService = analyticsService;
        this.analyticsBackgroundService = analyticsBackgroundService;
    }

    // Register operations

    @PostMapping("/page/visit")
    public ResponseEntity<Void> insertVisit(@RequestBody @Valid SiteVisitRequest request) {
        analyticsService.insertVisit(request);
        return new ResponseEntity<>(HttpStatus.ACCEPTED);
    }

    @PostMapping("/page/action")
    public ResponseEntity<Void> registerUserAbandonment(@RequestBody @Valid PageAnalyticsRequest request) {
        analyticsService.insertPageAnalytic(request.getPage(), request.getAction());
        return new ResponseEntity<>(HttpStatus.ACCEPTED);
    }

    // Get operations

    @GetMapping("/statistics/page/most-abandonment")
    public ResponseEntity<List<PageAnalytics>> getMostAbandonmentPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        List<PageAnalytics> pageAnalytics = analyticsService.getTopPagesByUserAbandonment(pageable);
        return new ResponseEntity<>(pageAnalytics, HttpStatus.OK);
    }

    @GetMapping("/statistics/geo-visits")
    public ResponseEntity<List<LocationVisitCount>> getGeographicVisits() {
        List<LocationVisitCount> visits = analyticsService.getGeographicVisitCounts();
        return ResponseEntity.ok(visits);
    }

    @GetMapping("/statistics/page/help-button-clicks")
    public ResponseEntity<List<PageAnalytics>> getMostHelpButtonClicks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        List<PageAnalytics> pageAnalytics = analyticsService.getTopPagesByHelpButtonClicks(pageable);
        return new ResponseEntity<>(pageAnalytics, HttpStatus.OK);
    }

    @GetMapping("/statistics/page/most-popular")
    public ResponseEntity<List<PageAnalytics>> getMostPopularPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        List<PageAnalytics> pageAnalytics = analyticsService.getTopPagesByTotalVisits(pageable);
        return new ResponseEntity<>(pageAnalytics, HttpStatus.OK);
    }

    @GetMapping("/statistics/year/total-metrics")
    public ResponseEntity<YearVisitMetrics> getTotalYearMetrics(@RequestParam int year) {
        YearVisitMetrics pageAnalytics = analyticsService.getYearMetrics(year);
        return new ResponseEntity<>(pageAnalytics, HttpStatus.OK);
    }

    @GetMapping("/statistics/page/visits")
    public ResponseEntity<List<?>> getVisitsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam boolean byDay
    ) throws ParseException {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        // Parse and adjust the start date to the beginning of the day
        Date start = dateFormat.parse(startDate);
        Calendar startCal = Calendar.getInstance();
        startCal.setTime(start);
        startCal.set(Calendar.HOUR_OF_DAY, 0);
        startCal.set(Calendar.MINUTE, 0);
        startCal.set(Calendar.SECOND, 0);
        startCal.set(Calendar.MILLISECOND, 0);
        Date startDateInitDay = startCal.getTime();

        // Parse and adjust the end date to the end of the day
        Date end = dateFormat.parse(endDate);
        Calendar endCal = Calendar.getInstance();
        endCal.setTime(end);
        endCal.set(Calendar.HOUR_OF_DAY, 23);
        endCal.set(Calendar.MINUTE, 59);
        endCal.set(Calendar.SECOND, 59);
        endCal.set(Calendar.MILLISECOND, 999);
        Date endDateEndDay = endCal.getTime();

        // Pagination setup
        Pageable pageable = PageRequest.of(page, size);

        // Fetch visits within the date range
        List<?> visits = analyticsService.getPageVisitBetween(
                startDateInitDay,
                endDateEndDay,
                pageable,
                byDay
        );

        // Return the visits along with the original date strings
        return ResponseEntity.ok(visits);
    }

    // Development environment operations

    @GetMapping("/force-computation")
    public ResponseEntity<Void> forceComputation() {
        analyticsBackgroundService.computeDayVisits();
        return new ResponseEntity<>(HttpStatus.ACCEPTED);
    }

}
