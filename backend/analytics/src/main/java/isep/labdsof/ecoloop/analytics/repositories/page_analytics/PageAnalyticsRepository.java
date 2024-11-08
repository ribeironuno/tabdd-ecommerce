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

    /**
     * Retrieve page analytics for a specific page.
     *
     * @param pageId The ID of the page.
     * @return Optional containing the PageAnalytics for the given pageId.
     */
    @Query("{ 'page' : ?0 }")
    Optional<PageAnalytics> getPageAnalytics(String pageId);

    /**
     * Find the top pages with the highest user abandonment rates.
     * The pages are sorted by user abandonment in descending order.
     *
     * @param pageable The pagination information.
     * @return A list of PageAnalytics ordered by user abandonment in descending order.
     */
    @Query(value = "{}", sort = "{ 'userAbandonment': -1 }")
    List<PageAnalytics> findTopPagesByUserAbandonment(Pageable pageable);

    /**
     * Find the top pages with the most help button clicks.
     * The pages are sorted by help button clicks in descending order.
     *
     * @param pageable The pagination information.
     * @return A list of PageAnalytics ordered by help button clicks in descending order.
     */
    @Query(value = "{}", sort = "{ 'helpButtonClicks': -1 }")
    List<PageAnalytics> findTopPagesByHelpButtonClicks(Pageable pageable);

    /**
     * Find the top pages with the most visits.
     * The pages are sorted by visits in descending order.
     *
     * @param pageable The pagination information.
     * @return A list of PageAnalytics ordered by visits in descending order.
     */
    @Query(value = "{}", sort = "{ 'totalVisits': -1 }")
    List<PageAnalytics> findTopPagesByTotalVisits(Pageable pageable);

}