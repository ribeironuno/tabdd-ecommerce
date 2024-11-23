import json
import random

# Function to generate random data for a page
def generate_page_data(page):
    return {
        "page": page,
        "helpButtonClicks": random.randint(10, 200),
        "userAbandonment": random.randint(5, 50),
        "totalVisits": random.randint(500, 5000)
    }

# List of pages
pages = [
    "product/keyboard/123",
    "product/monitor/123",
    "product/computer/123",
    "product/headsets/123",
    "product/smartphone/123"
]

# Generate data for each page
data = [generate_page_data(page) for page in pages]

# Save to a JSON file
output_file = "page_data.json"
with open(output_file, "w") as file:
    json.dump(data, file, indent=2)

print(f"Data successfully written to {output_file}")