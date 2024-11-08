package isep.labdsof.ecoloop.analytics.bootstrap;

import com.fasterxml.jackson.databind.ObjectMapper;
import isep.labdsof.ecoloop.analytics.domain.helpers.YearVisitMetrics;
import isep.labdsof.ecoloop.analytics.repositories.visits.YearVisitMetricsRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
public class YearVisitMetricsBootstrap implements CommandLineRunner {

    private final YearVisitMetricsRepository yearVisitMetricsRepository;
    private final ObjectMapper objectMapper;

    public YearVisitMetricsBootstrap(YearVisitMetricsRepository yearVisitMetricsRepository, ObjectMapper objectMapper) {
        this.yearVisitMetricsRepository = yearVisitMetricsRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws IOException {
        if (yearVisitMetricsRepository.count() == 0) {
            ClassPathResource resource = new ClassPathResource("bootstrap/year-visit-metrics.json");
            List<YearVisitMetrics> yearVisitMetricsList = objectMapper.readValue(resource.getFile(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, YearVisitMetrics.class));
            yearVisitMetricsRepository.saveAll(yearVisitMetricsList);

            // A full year example
            resource = new ClassPathResource("bootstrap/year-visit-metrics-2023.json");
            yearVisitMetricsList = objectMapper.readValue(resource.getFile(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, YearVisitMetrics.class));
            yearVisitMetricsRepository.saveAll(yearVisitMetricsList);
        }
    }
}