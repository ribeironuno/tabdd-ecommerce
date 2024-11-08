package isep.labdsof.ecoloop.analytics.bootstrap;


import com.fasterxml.jackson.databind.ObjectMapper;
import isep.labdsof.ecoloop.analytics.domain.core.PageAnalytics;
import isep.labdsof.ecoloop.analytics.repositories.page_analytics.PageAnalyticsRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.util.List;

@Component
public class PageAnalyticsBootstrap implements CommandLineRunner {

    private final PageAnalyticsRepository pageAnalyticsRepository;
    private final ObjectMapper objectMapper;

    public PageAnalyticsBootstrap(PageAnalyticsRepository pageAnalyticsRepository, ObjectMapper objectMapper) {
        this.pageAnalyticsRepository = pageAnalyticsRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws IOException {
        if (pageAnalyticsRepository.count() == 0) {
            ClassPathResource resource = new ClassPathResource("/bootstrap/page-analytics-collection.json");
            List<PageAnalytics> pageAnalyticsList = objectMapper.readValue(resource.getFile(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, PageAnalytics.class));
            pageAnalyticsRepository.saveAll(pageAnalyticsList);
        }
    }
}