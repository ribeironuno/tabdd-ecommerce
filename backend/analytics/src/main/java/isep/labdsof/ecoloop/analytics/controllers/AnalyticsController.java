package isep.labdsof.ecoloop.analytics.controllers;

import isep.labdsof.ecoloop.analytics.domain.core.PageAnalytics;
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

    // Development operations

    @GetMapping("/force-computation")
    public ResponseEntity<Void> forceComputation() {
        analyticsBackgroundService.computeDayVisits();
        return new ResponseEntity<>(HttpStatus.ACCEPTED);
    }

}
