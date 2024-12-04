import datetime
import random
from datetime import timedelta

from faker import Faker

from controllers.dtos.order_dtos import OrderLogAuthor, OrderStatus
from data_gen.common import gen_address

fake = Faker()


def gen_voucher(date_lb: datetime):
    return {
        "public_id": str(fake.uuid4()),
        "expires_at": fake.date_time_between(start_date=date_lb + timedelta(days=1),
                                             end_date=date_lb + timedelta(days=14)).isoformat(),
        "value": random.choice([5, 10, 20]),
        "used": True
    }


def _gen_order_log(date_lb: datetime, plus_days_lb: int, plus_days_ub: int, author: OrderLogAuthor, status: OrderStatus,
                   address: dict):
    return {
        'created_at': fake.date_time_between(start_date=date_lb + timedelta(days=plus_days_lb),
                                             end_date=date_lb + timedelta(days=plus_days_ub)).isoformat(),
        'author': author.name,
        'order_status': status.name,
        'notes': None,
        'location': address
    }


def _gen_order_logs(date_lb: datetime):
    logs = []
    suspended = [True, False]
    probabilities = [0.15, 0.85]
    suspended = random.choices(suspended, probabilities)[0]
    warehouse_location = gen_address()

    if suspended:
        log = _gen_order_log(date_lb, 0, 1, OrderLogAuthor.WAREHOUSE, OrderStatus.SUSPENDED, warehouse_location)
        logs.append(log)
    else:
        warehouse_log_counter = 0
        curr_time_stamp = date_lb

        while warehouse_log_counter < 3:
            warehouse_log_counter += 1
            log = _gen_order_log(curr_time_stamp, 1, 3, OrderLogAuthor.WAREHOUSE,
                                 OrderStatus.get_status_by_number(warehouse_log_counter), warehouse_location)

            logs.append(log)
            curr_time_stamp = datetime.datetime.fromisoformat(log['created_at'])

        transit_log_counter = 0
        num_of_transit_logs = random.randint(1, 3) + 1

        while transit_log_counter < num_of_transit_logs:
            transit_log_counter += 1

            if transit_log_counter == num_of_transit_logs - 1:
                order_status = 5
            else:
                order_status = 4

            log = _gen_order_log(curr_time_stamp, 2, 5, OrderLogAuthor.DELIVERY_SERVICE,
                                 OrderStatus.get_status_by_number(order_status), gen_address())

            logs.append(log)
            curr_time_stamp = datetime.datetime.fromisoformat(log['created_at'])

    return logs


def _gen_order_item(item, is_product: bool):
    if is_product:
        quantity = random.randint(1, 2)
    else:
        quantity = None

    return {
        'item_id': item['id'],
        'name': item['name'],
        'quantity': quantity,
        'unit_sale_price': item['sale_price']
    }


def _gen_order_items(products, services):
    order_items = []
    total = 0

    items_as_product = [True, False]
    probabilities = [0.7, 0.3]
    items_as_product = random.choices(items_as_product, probabilities)[0]

    if items_as_product:
        products = random.sample(products, random.randint(1, 3))

        for product in products:
            order_item = _gen_order_item(product, True)
            total += product['sale_price'] * order_item['quantity']
            order_items.append(order_item)
    else:
        service = random.choice(services)
        order_item = _gen_order_item(service, False)
        total += service['sale_price']
        order_items.append(order_item)

    return total, order_items


def _gen_order(customers: list[dict], products: list[dict], services: list[dict], date_ub: datetime):
    customer = random.choice(customers)
    uses_voucher = random.choice([True, False])
    created_at = fake.date_time_between(start_date=customer['acceptance_date'] + timedelta(days=1), end_date=date_ub)
    logs = _gen_order_logs(created_at)
    total, order_items = _gen_order_items(products, services)
    preparation_time_h, delivery_time_h = None, None

    if logs[-1]['order_status'] != "SUSPENDED":
        preparation_time_h = (datetime.datetime.strptime(
            logs[2]['created_at'], '%Y-%m-%dT%H:%M:%S.%f') - created_at).total_seconds() / 3600
        delivery_time_h = (datetime.datetime.strptime(
            logs[-1]['created_at'], '%Y-%m-%dT%H:%M:%S.%f') - created_at).total_seconds() / 3600

    if uses_voucher:
        voucher = gen_voucher(created_at)
        total -= voucher['value']
        discount = voucher['value']
    else:
        voucher = None
        discount = 0

    if total > 100:
        shipping_fee = 0
    else:
        shipping_fee = round(random.uniform(5, 20), 2)

    return {
        'public_id': str(fake.uuid4()),
        'account_id': customer['account_id'],
        'created_at': created_at.isoformat(),
        'shipping_code': fake.unique.bothify(text="#####-?????"),
        'voucher': voucher,
        'total': round(total, 2),
        'discount': discount,
        'shipping_fee': shipping_fee,
        'status': logs[-1]['order_status'],
        'delivery_address': customer['address'],
        'logs': logs,
        'items': order_items,
        'preparation_time_h': round(preparation_time_h, 1) if preparation_time_h is not None else None,
        'delivery_time_h': round(delivery_time_h, 1) if delivery_time_h is not None else None,
    }


def gen_orders(amount_to_gen: int, customers: list[dict], products: list[dict], services: list[dict],
               date_ub: datetime):
    orders = []

    for _ in range(amount_to_gen):
        orders.append(_gen_order(customers, products, services, date_ub))

    return orders
