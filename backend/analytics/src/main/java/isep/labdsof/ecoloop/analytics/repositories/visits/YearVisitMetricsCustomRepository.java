package isep.labdsof.ecoloop.analytics.repositories.visits;

public interface YearVisitMetricsCustomRepository {

    void incTodayVisit();

    void registerNewDay(int year, int month, int day, int totalVisits);

}
