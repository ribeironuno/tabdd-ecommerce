import json
import random
from datetime import datetime, timedelta

from faker import Faker

from controllers.dtos.order_dtos import OrderLogAuthor, OrderStatus

fake = Faker()

ORDERS_TO_GEN = 100
CUSTOMERS_TO_GEN = 100
PRODUCTS_TO_GEN = 1000
REVIEW_LB = 15
REVIEW_UB = 80
DATE_LOWER_BOUND = datetime(2024, 1, 1)
DATE_UPPER_BOUND = datetime(2024, 11, 30)


def gen_address():
    return {
        'country': fake.country(),
        'city': fake.city(),
        'street': fake.street_address(),
        'postal_code': fake.postcode(),
    }


def gen_voucher(lb_time_stamp: datetime):
    return {
        "public_id": str(fake.uuid4()),
        "expires_at": fake.date_time_between(start_date=lb_time_stamp + timedelta(days=1),
                                             end_date=lb_time_stamp + timedelta(days=14)).isoformat(),
        "value": random.choice([5, 10, 20]),
        "used": True
    }


def gen_order_logs(lb_time_stamp):
    logs = []
    suspended = [True, False]
    probabilities = [0.15, 0.85]
    suspended = random.choices(suspended, probabilities)[0]
    warehouse_location = gen_address()

    if suspended:
        logs.append({
            'created_at': fake.date_time_between(start_date=lb_time_stamp,
                                                 end_date=lb_time_stamp + timedelta(days=1)).isoformat(),
            'author': OrderLogAuthor.WAREHOUSE.name,
            'order_status': OrderStatus.SUSPENDED.name,
            'notes': None,
            'location': warehouse_location
        })
    else:
        warehouse_log_counter = 1
        time_stamp = lb_time_stamp
        while warehouse_log_counter <= 3:
            logs.append({
                'created_at': time_stamp.isoformat(),
                'author': OrderLogAuthor.WAREHOUSE.name,
                'order_status': OrderStatus.get_status_by_number(warehouse_log_counter).name,
                'notes': None,
                'location': warehouse_location
            })
            time_stamp = fake.date_time_between(start_date=time_stamp + timedelta(days=1),
                                                end_date=time_stamp + timedelta(days=3))

            warehouse_log_counter += 1

        num_of_transit_logs = random.randint(1, 3) + 1
        transit_log_counter = 1
        while transit_log_counter <= num_of_transit_logs:
            order_status = 4
            if transit_log_counter == num_of_transit_logs: order_status = 5

            logs.append({
                'created_at': time_stamp.isoformat(),
                'author': OrderLogAuthor.DELIVERY_SERVICE.name,
                'order_status': OrderStatus.get_status_by_number(order_status).name,
                'notes': None,
                'location': gen_address()
            })
            time_stamp = fake.date_time_between(start_date=time_stamp + timedelta(days=2),
                                                end_date=time_stamp + timedelta(days=5))

            transit_log_counter += 1

    return logs


def gen_order_items(products):
    order_items = []
    total = 0

    products = random.sample(products, random.randint(1, 3))

    for product in products:
        quantity = random.randint(1, 2)
        total += product['sale_price'] * quantity
        order_items.append({
            'item_id': product['id'],
            'name': product['name'],
            'quantity': quantity,
            'unit_sale_price': product['sale_price'],
        })

    return total, order_items


def gen_orders(customers, products):
    orders = []

    for _ in range(ORDERS_TO_GEN):
        selected_costumer = random.choice(customers)
        uses_voucher = random.choice([True, False])
        voucher = None
        created_at = fake.date_time_between(start_date=selected_costumer['acceptance_date'] + timedelta(days=1),
                                            end_date=DATE_UPPER_BOUND)

        logs = gen_order_logs(created_at)
        total, order_items = gen_order_items(products)
        discount = 0

        if uses_voucher:
            voucher = gen_voucher(created_at)
            total -= voucher['value']
            discount = voucher['value']

        if total > 100:
            shipping_fee = 0
        else:
            shipping_fee = round(random.uniform(5, 20), 2)

        order = {
            'public_id': str(fake.uuid4()),
            'account_id': selected_costumer['account_id'],
            'created_at': created_at.isoformat(),
            'shipping_code': fake.unique.bothify(text="#####-?????"),
            'voucher': voucher,
            'total': round(total, 2),
            'discount': discount,
            'shipping_fee': shipping_fee,
            'status': logs[-1]['order_status'],
            'delivery_address': {
                'country': selected_costumer['address']['country'],
                'city': selected_costumer['address']['city'],
                'street': selected_costumer['address']['street'],
                'postal_code': selected_costumer['address']['postal_code'],
            },
            'logs': logs,
            'items': order_items,
        }
        orders.append(order)
    return orders


def gen_customers():
    customers = []

    for _ in range(CUSTOMERS_TO_GEN):
        account_id = str(fake.uuid4())
        vat_number = fake.unique.bothify(text="#########")

        customer = {
            "account_id": account_id,
            "vat_number": vat_number,
            "name": fake.name(),
            "code": "CUST" + vat_number + "-" + account_id[0:5],
            "email": fake.unique.email(),
            "password": "secretpassword",
            "acceptance_date": fake.date_time_between(start_date=DATE_LOWER_BOUND, end_date=DATE_UPPER_BOUND),
            "loyalty_points": 0,
            "address": gen_address()
        }
        customers.append(customer)
    return customers


def gen_review(product_id: str, account_id):
    return {
        'id': str(fake.uuid4()),
        'schemaVersion': 1,
        'productId': product_id,
        'accountId': account_id,
        'rating': random.randint(1, 5),
        'comment': fake.text(max_nb_chars=150),
    }


def gen_price_history():
    history = []
    time_stamp = DATE_LOWER_BOUND
    next_time_stamp = None
    changes = random.randint(1, 5)

    for _ in range(changes):
        next_time_stamp = time_stamp + timedelta(days=random.randint(30, 60))
        history.append({
            "start_date": time_stamp.isoformat(),
            "end_date": next_time_stamp.isoformat(),
            "price": round(random.uniform(10, 200), 2),
        })

    history.append({
        "start_date": next_time_stamp.isoformat(),
        "end_date": datetime.now().isoformat(),
        "price": round(random.uniform(10, 200), 2),
    })
    return history


def gen_product(customers, warehouses):
    product_id = str(fake.uuid4())
    num_of_suppliers = random.randint(1, 5)
    suppliers = []
    num_of_reviews = random.randint(1, 1)
    reviews = []
    total_rating = 0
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
        [["mobile phones", "laptops", "televisions", "headphones"],
         ["tools", "paint", "gardening", "plumbing"],
         ["fiction", "non-fiction", "children's books", "ebooks"],
         ["action", "adventure", "sports", "puzzle"],
         ["mens fashion", "womens fashion", "kids clothing", "shoes"],
         ["furniture", "decor", "lighting", "appliances"],
         ["skincare", "hair care", "makeup", "fragrances"],
         ["fitness", "cycling", "camping", "yoga"]
         ]
    ]

    product_name = [
        "Smartphone", "Calculator", "SmartWatch", "Book", "Laptop", "Desktop", "Monitor",
        "Tablet", "Headphones", "Keyboard", "Mouse", "Speaker", "Camera", "Printer",
        "Smart TV", "Drone", "Smart Glasses", "E-reader", "Router", "Game Console",
        "VR Headset", "Projector", "Flash Drive", "External Hard Drive", "Power Bank",
        "Smart Speaker", "Bluetooth Earbuds", "Smart Thermostat", "Smart Bulb", "Fitness Tracker"
    ]

    category_index = random.randint(0, 7)
    subcategory_index = random.randint(0, 3)

    for _ in range(num_of_suppliers):
        suppliers.append(fake.company())

    for _ in range(num_of_reviews):
        review = gen_review(product_id=product_id, account_id=random.choice(customers)['account_id'])
        total_rating += review['rating']
        reviews.append(review)

    price_history = gen_price_history()
    warehouses = random.sample(warehouses, random.randint(2, 5))

    for warehouse in warehouses:
        stock = random.randint(20, 90)
        min_stock = random.randint(40, 60)
        warehouse['stock'] = stock
        warehouse['live_stock'] = stock
        warehouse['min_stock'] = min_stock

    return {
        "id": product_id,
        "schema_version": 1,
        "name": random.choice(product_name) + " Ref. " + fake.bothify(text="###"),
        "description": fake.text(max_nb_chars=100),
        "brand": fake.bothify(text="???"),
        "suppliers_list": suppliers,
        "primary_supplier": random.choice(suppliers),
        "iva": random.choice([6, 13, 23]),
        "sale_price": price_history[-1]['price'],
        "purchase_price": round(random.uniform(10, 50), 2),
        "price_history": price_history,
        "warehouses": warehouses,
        "reviews": reviews,
        "average_rating": total_rating / num_of_reviews,
        "general_category": categories[0][category_index],
        "ancestor_categories": [categories[0][category_index], categories[1][category_index][subcategory_index]],
        "num_reviews": len(reviews),
        "total_rating": total_rating,
        "physical_attributes": [
            {"type": "Color", "value": random.choice(["Blue", "Green", "Red"])},
            {"type": "Weight", "value": str(random.randint(20, 3000)) + "g"},
            {"type": "Dimensions", "value": str(random.randint(10, 500)) + " x " + str(random.randint(10, 500)) + "mm"},
        ],
        "technicalAttributes": [
            {"type": fake.text(max_nb_chars=15), "value": fake.text(max_nb_chars=15)},
            {"type": fake.text(max_nb_chars=15), "value": fake.text(max_nb_chars=15)},
            {"type": fake.text(max_nb_chars=15), "value": fake.text(max_nb_chars=15)}
        ]
    }


def gen_warehouses():
    warehouses = []

    for _ in range(10):
        warehouses.append({
            "id": str(fake.uuid4()),
            "schema_version": 1,
            "code": fake.bothify(text="???"),
            "name": "Warehouse " + fake.name(),
            "location": gen_address(),
            "capacity": random.randint(5000, 10000),
        })

    return warehouses


def gen_products(customers, warehouses):
    products = []

    for _ in range(PRODUCTS_TO_GEN):
        products.append(gen_product(customers, warehouses))

    return products


if __name__ == '__main__':
    customers = gen_customers()
    warehouses = gen_warehouses()
    products = gen_products(customers, warehouses)
    orders = gen_orders(customers, products)

    with open('out/customers.json', 'w') as file:
        customers = [
            {**customer, 'acceptance_date': customer['acceptance_date'].isoformat()}
            for customer in customers
        ]
        json.dump(customers, file, indent=2)

    with open('out/orders.json', 'w') as file:
        json.dump(orders, file, indent=2)

    with open('out/warehouses.json', 'w') as file:
        json.dump(warehouses, file, indent=2)

    with open('out/products.json', 'w') as file:
        json.dump(products, file, indent=2)

    with open('out/orders.json', 'w') as file:
        json.dump(orders, file, indent=2)
