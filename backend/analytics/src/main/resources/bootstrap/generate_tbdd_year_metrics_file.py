import random
from datetime import datetime, timedelta
import json


# Function to generate the date and day numbers for the given year
def generate_dates_for_year(year):
    start_date = datetime(year, 1, 1)
    day_dates = []

    for i in range(365):
        day = start_date + timedelta(days=i)
        day_number = i + 1
        day_dates.append({
            "date": day.strftime("%Y-%m-%dT00:00:00Z"),
            "dayNumber": day_number,
            "visits": random.randint(300, 800)  # Random visit count between 300 and 800
        })

    return day_dates


# Function to generate weekly visit data for the given year
def generate_weekly_visits(year, day_dates):
    start_date = datetime(year, 1, 1)
    weekly_visits = []

    # 52 weeks in a year, create a range of 7 days for each week
    for week_num in range(52):
        week_start = start_date + timedelta(weeks=week_num)
        week_end = week_start + timedelta(days=6)

        # Filter the day dates to get only the days in this week
        week_days = [day for day in day_dates if
                     week_start <= datetime.strptime(day["date"], "%Y-%m-%dT00:00:00Z") <= week_end]

        # Calculate the total visits for this week
        week_visits = sum(day["visits"] for day in week_days)

        weekly_visits.append({
            "startDate": week_start.strftime("%Y-%m-%dT00:00:00Z"),
            "endDate": week_end.strftime("%Y-%m-%dT00:00:00Z"),
            "weekNumber": week_num + 1,
            "visits": week_visits
        })

    return weekly_visits


# Main function to generate the complete JSON structure for YearVisitMetrics
def generate_year_visit_metrics(year):
    day_dates = generate_dates_for_year(year)
    weekly_visits = generate_weekly_visits(year, day_dates)

    # Calculate the total visits for the year
    total_year_visits = sum(day["visits"] for day in day_dates)
    today_visits = day_dates[-1]["visits"]  # Visits on the last day of the year

    return {
        "year": f"{year}-test",  # Test identifier added to year
        "todayVisits": today_visits,
        "totalYearVisits": total_year_visits,
        "dayDates": day_dates,
        "weeklyVisits": weekly_visits
    }


# Generate data for a specific year (e.g., 2023)
year = 2023
year_visit_metrics = generate_year_visit_metrics(year)

# Save to a JSON file
output_file = f"year_visit_metrics_{year}.json"
with open(output_file, "w") as f:
    json.dump([year_visit_metrics], f, indent=4)

print(f"Year visit metrics data for {year} has been written to {output_file}")
