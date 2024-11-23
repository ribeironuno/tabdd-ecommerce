import json
import random
from datetime import datetime, timedelta

# Function to generate a random date in the last 30 days
def generate_random_date():
    random_days_ago = random.randint(0, 30)
    random_time_offset = random.randint(0, 24 * 60 * 60)  # Random seconds in a day
    random_date = datetime.now() - timedelta(days=random_days_ago, seconds=random_time_offset)
    return random_date.isoformat()

# Function to generate a random location
def generate_random_location():
    longitude = random.uniform(-180, 180)
    latitude = random.uniform(-90, 90)
    return {
        "type": "point",
        "coordinates": [longitude, latitude]
    }

# Function to generate a visit record
def generate_visit_record(page):
    return {
        "year": 2024,
        "month": random.randint(1, 12),  # Random month for diversity
        "day": random.randint(1, 28),   # Random day (simplify by avoiding 29-31)
        "date": generate_random_date(),
        "page": page,
        "location": generate_random_location(),
        "_class": "isep.labdsof.ecoloop.analytics.domain.core.SiteVisit"
    }

# Main script
def main():
    # Read the JSON file
    input_file = "random_page_data.json"
    output_file = "site-visit-collection.json"
    num_visits_per_page = 10  # Number of visits to generate per page

    with open(input_file, "r") as file:
        page_data = json.load(file)

    # Generate site visit records for each page
    visit_records = []
    for entry in page_data:
        page = entry["_id"]
        for _ in range(num_visits_per_page):
            visit_records.append(generate_visit_record(page))

    # Write the generated records to a JSON file
    with open(output_file, "w") as file:
        json.dump(visit_records, file, indent=2)

    print(f"Site visit data successfully written to {output_file}")

if __name__ == "__main__":
    main()