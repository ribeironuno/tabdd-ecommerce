package isep.labdsof.ecoloop.analytics.repositories.page_analytics;

import isep.labdsof.ecoloop.analytics.domain.core.PageAnalytics;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PageAnalyticsRepository extends MongoRepository<PageAnalytics, String>, PageAnalyticsRepositoryCustom {

    @Query("{ 'page' : ?0 }")
    Optional<PageAnalytics> getPageAnalytics(String pageId);

    @Query(value = "{}", sort = "{ 'userAbandonment': -1 }")
    List<PageAnalytics> findTopPagesByUserAbandonment(Pageable pageable);

    @Query(value = "{}", sort = "{ 'helpButtonClicks': -1 }")
    List<PageAnalytics> findTopPagesByHelpButtonClicks(Pageable pageable);

    @Query(value = "{}", sort = "{ 'totalVisits': -1 }")
    List<PageAnalytics> findTopPagesByTotalVisits(Pageable pageable);

}