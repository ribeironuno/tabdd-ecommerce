package isep.labdsof.ecoloop.analytics.bootstrap;

import com.fasterxml.jackson.databind.ObjectMapper;
import isep.labdsof.ecoloop.analytics.domain.core.SiteVisit;
import isep.labdsof.ecoloop.analytics.repositories.visits.SiteVisitRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
public class SiteVisitBootstrap implements CommandLineRunner {

    private final SiteVisitRepository siteVisitRepository;
    private final ObjectMapper objectMapper;

    public SiteVisitBootstrap(SiteVisitRepository siteVisitRepository, ObjectMapper objectMapper) {
        this.siteVisitRepository = siteVisitRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws IOException {
        if (siteVisitRepository.count() == 0) {
            ClassPathResource resource = new ClassPathResource("bootstrap/site-visit-collection.json");
            List<SiteVisit> siteVisitList = objectMapper.readValue(resource.getFile(),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, SiteVisit.class));
            siteVisitRepository.saveAll(siteVisitList);
        }
    }
}