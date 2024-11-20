import json
import random
from datetime import datetime, timedelta

from faker import Faker

from controllers.dtos.order_dtos import OrderLogAuthor, OrderStatus

fake = Faker()

ORDERS_TO_GEN = 100
CUSTOMERS_TO_GEN = 100
REVIEW_LB = 15
REVIEW_UB = 80
DATE_LOWER_BOUND = datetime(2024, 1, 1)
DATE_UPPER_BOUND = datetime(2024, 11, 30)


def gen_voucher(lb_time_stamp: datetime):
    return {
        "public_id": str(fake.uuid4()),
        "expires_at": fake.date_time_between(start_date=lb_time_stamp + timedelta(days=1),
                                             end_date=lb_time_stamp + timedelta(days=14)).isoformat(),
        "value": random.choice([5, 10, 20]),
        "used": True
    }


def gen_order_logs(lb_time_stamp, warehouse_location):
    logs = []
    suspended = [True, False]
    probabilities = [0.15, 0.85]
    suspended = random.choices(suspended, probabilities)[0]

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
                'location': {
                    'country': fake.country(),
                    'city': fake.city(),
                    'street': fake.street_address(),
                    'postal_code': fake.postcode(),
                }
            })
            time_stamp = fake.date_time_between(start_date=time_stamp + timedelta(days=2),
                                                end_date=time_stamp + timedelta(days=5))

            transit_log_counter += 1

    return logs


def gen_orders(customers):
    orders = []

    for _ in range(ORDERS_TO_GEN):
        selected_costumer = random.choice(customers)
        uses_voucher = random.choice([True, False])
        voucher = None
        created_at = fake.date_time_between(start_date=selected_costumer['acceptance_date'] + timedelta(days=1),
                                            end_date=DATE_UPPER_BOUND)

        logs = gen_order_logs(created_at,
                              {'country': 'Portugal', 'city': 'St tirso', 'street': 'xpto', 'postal_code': '12345'})

        if uses_voucher:
            voucher = gen_voucher(created_at)

        order = {
            'public_id': str(fake.uuid4()),
            'account_id': selected_costumer['account_id'],
            'created_at': created_at.isoformat(),
            'shipping_code': fake.unique.bothify(text="#####-?????"),
            'voucher': voucher,
            'total': 0,
            'discount': 0,
            'shipping_fee': 0,
            'status': logs[-1]['order_status'],
            'delivery_address': {
                'country': selected_costumer['address']['country'],
                'city': selected_costumer['address']['city'],
                'street': selected_costumer['address']['street'],
                'postal_code': selected_costumer['address']['postal_code'],
            },
            'logs': logs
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
            "address": {
                "country": fake.country(),
                "city": fake.city(),
                "street": fake.street_address(),
                "postal_code": fake.postcode()
            }
        }
        customers.append(customer)
    return customers

def gen_review(product_id: str, account_id):
    return {
        'schemaVersion': 1,
        'productId': product_id,
        'accountId': account_id,
        'rating': random.randint(1, 5),
        'comment': fake.text(max_nb_chars=150),
    }

def gen_product():
    return {
        "schema_version": 1,
        "name": fake.catch_phrase(),
        "description": fake.text(max_nb_chars=100),
        "brand": fake.company(),
        "suppliers_list": [fake.company(), fake.company()],
        "primary_supplier": fake.company(),
        "iva": round(random.uniform(5, 25), 2),
        "sale_price": round(random.uniform(500, 1000), 2),
        "purchase_price": round(random.uniform(300, 500), 2),
        "purchase_counter": random.randint(0, 100),
        "price_history": None,
        "reviews": gen_review("1", "1")
    }

if __name__ == '__main__':
    #customers = gen_customers()
    #orders = gen_orders(customers)
    product = gen_product()
    print(product)

    # with open('customers.json', 'w') as file:
    #     customers = [
    #         {**customer, 'acceptance_date': customer['acceptance_date'].isoformat()}
    #         for customer in customers
    #     ]
    #     json.dump(customers, file, indent=2)
    #
    # with open('orders.json', 'w') as file:
    #     json.dump(orders, file, indent=2)
