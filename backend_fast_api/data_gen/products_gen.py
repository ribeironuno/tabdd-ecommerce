import random

from faker import Faker

from data_gen.common import gen_item

fake = Faker()

categories = [
    [
        "electronics",
        "bricolage",
        "books",
        "video games",
        "clothing",
        "home & furniture",
        "beauty",
        "sports & outdoors"
    ],
    [
        ["mobile phones", "laptops", "televisions", "headphones"],
        ["tools", "paint", "gardening", "plumbing"],
        ["fiction", "non-fiction", "children's books", "ebooks"],
        ["action", "adventure", "sports", "puzzle"],
        ["mens fashion", "womens fashion", "kids clothing", "shoes"],
        ["furniture", "decor", "lighting", "appliances"],
        ["skincare", "hair care", "makeup", "fragrances"],
        ["fitness", "cycling", "camping", "yoga"]
    ]
]

product_names = [
    "Smartphone", "Calculator", "SmartWatch", "Book", "Laptop", "Desktop", "Monitor",
    "Tablet", "Headphones", "Keyboard", "Mouse", "Speaker", "Camera", "Printer",
    "Smart TV", "Drone", "Smart Glasses", "E-reader", "Router", "Game Console",
    "VR Headset", "Projector", "Flash Drive", "External Hard Drive", "Power Bank",
    "Smart Speaker", "Bluetooth Earbuds", "Smart Thermostat", "Smart Bulb", "Fitness Tracker"
]


def _gen_product(customers: list[dict], warehouses: list[dict], num_suppliers_lb: int, num_suppliers_ub: int,
                 num_reviews_lb: int, num_reviews_ub: int, price_lb: float, price_ub: float, num_price_entries_lb: int,
                 num_price_entries_ub: int, date_lb, purchase_price_lb: float, purchase_price_ub: float):
    generic_item = gen_item(customers, num_suppliers_lb, num_suppliers_ub, num_reviews_lb, num_reviews_ub, price_lb,
                            price_ub, num_price_entries_lb, num_price_entries_ub, date_lb, purchase_price_lb,
                            purchase_price_ub)

    generic_item['name'] = random.choice(product_names) + " Ref. " + fake.bothify(text="###")
    generic_item['warehouses'] = random.sample(warehouses, random.randint(2, 5))

    category_index = random.randint(0, 7)  # careful if categories var changes
    subcategory_index = random.randint(0, 3)  # careful if categories var changes
    generic_item['general_category'] = categories[0][category_index]
    generic_item['ancestor_categories'] = [categories[0][category_index],
                                           categories[1][category_index][subcategory_index]]
    generic_item['physical_attributes'] = [
        {"type": "Color", "value": random.choice(["Blue", "Green", "Red"])},
        {"type": "Weight", "value": str(random.randint(20, 3000)) + "g"},
        {"type": "Dimensions", "value": str(random.randint(10, 500)) + " x " + str(random.randint(10, 500)) + "mm"}
    ]

    generic_item['technical_attributes'] = [
        {"type": fake.text(max_nb_chars=15), "value": fake.text(max_nb_chars=15)},
        {"type": fake.text(max_nb_chars=15), "value": fake.text(max_nb_chars=15)},
        {"type": fake.text(max_nb_chars=15), "value": fake.text(max_nb_chars=15)}
    ]

    return generic_item


def gen_products(amount_to_gen: int, customers: list[dict], warehouses: list[dict], num_suppliers_lb: int,
                 num_suppliers_ub: int, num_reviews_lb: int, num_reviews_ub: int, price_lb: float, price_ub: float,
                 num_price_entries_lb: int, num_price_entries_ub: int, date_lb, purchase_price_lb: float,
                 purchase_price_ub: float):
    products = []

    for warehouse in warehouses:
        stock = random.randint(20, 90)
        min_stock = random.randint(40, 60)
        warehouse['stock'] = stock
        warehouse['live_stock'] = stock
        warehouse['min_stock'] = min_stock

    for _ in range(amount_to_gen):
        products.append(
            _gen_product(customers, warehouses, num_suppliers_lb, num_suppliers_ub, num_reviews_lb, num_reviews_ub,
                         price_lb, price_ub, num_price_entries_lb, num_price_entries_ub, date_lb, purchase_price_lb,
                         purchase_price_ub))

    return products
