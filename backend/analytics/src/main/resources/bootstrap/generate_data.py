import json
import random


# Function to generate a random page path
def generate_random_page():
    prefixes = ["product"]
    products = ["keyboard", "monitor", "computer", "headsets", "smartphone", "printer", "scanner", "mouse", "tablet"]
    prefix = random.choice(prefixes)
    product = random.choice(products)
    product_id = random.randint(100, 999)
    return f"{prefix}/{product}/{product_id}"


# Function to generate random data for a page
def generate_page_data(page):
    return {
        "_id": page,
        "helpButtonClicks": random.randint(10, 200),
        "userAbandonment": random.randint(5, 50),
        "totalVisits": random.randint(500, 5000)
    }


# Random number of pages
num_pages = 200

# Generate unique random pages
pages = {generate_random_page() for _ in range(num_pages)}

# Generate data for each page
data = [generate_page_data(page) for page in pages]

# Save to a JSON file
output_file = "random_page_data.json"
with open(output_file, "w") as file:
    json.dump(data, file, indent=2)

print(f"Data successfully written to {output_file}")
