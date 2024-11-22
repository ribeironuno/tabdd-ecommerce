import random
from datetime import datetime, timedelta

from faker import Faker

fake = Faker()


def gen_address():
    return {
        'country': fake.country(),
        'city': fake.city(),
        'street': fake.street_address(),
        'postal_code': fake.postcode(),
    }


def _gen_review(product_id: str, account_id: str):
    return {
        'id': str(fake.uuid4()),
        'schemaVersion': 1,
        'productId': product_id,
        'accountId': account_id,
        'rating': random.randint(1, 5),
        'comment': fake.text(max_nb_chars=150),
    }


def _gen_reviews(amount_to_gen: int, product_id: str, customers: list[dict]):
    reviews = []
    total_rating = 0

    for _ in range(amount_to_gen):
        review = _gen_review(product_id, random.choice(customers)['account_id'])
        total_rating += review['rating']
        reviews.append(review)

    return total_rating, reviews


def _gen_price_history_entry(time_stamp: datetime, price_lb: float, price_ub: float, now: bool):
    if now:
        next_time_stamp = datetime.now()
    else:
        # careful to not go into the future...
        next_time_stamp = time_stamp + timedelta(days=random.randint(30, 60))

    return {
        "start_date": time_stamp.isoformat(),
        "end_date": next_time_stamp.isoformat(),
        "price": round(random.uniform(price_lb, price_ub), 2),
    }


def _gen_price_history(price_lb: float, price_ub: float, num_price_entries_lb: int, num_price_entries_ub: int, date_lb):
    history = []
    amount_to_gen = random.randint(num_price_entries_lb, num_price_entries_ub)
    current_time_stamp = date_lb

    for _ in range(amount_to_gen):
        entry = _gen_price_history_entry(current_time_stamp, price_lb, price_ub, False)
        current_time_stamp = datetime.strptime(entry['end_date'].split('T')[0], '%Y-%m-%d').date()
        history.append(entry)

    history.append(_gen_price_history_entry(current_time_stamp, price_lb, price_ub, True))
    return history


def _gen_suppliers(amount_to_gen: int):
    suppliers = []

    for _ in range(amount_to_gen):
        suppliers.append(fake.company())

    return suppliers


def gen_item(customers: list[dict], num_suppliers_lb: int, num_suppliers_ub: int, num_reviews_lb: int,
             num_reviews_ub: int, price_lb: float, price_ub: float, num_price_entries_lb: int, num_price_entries_ub: int,
             date_lb, purchase_price_lb: float, purchase_price_ub: float):
    product_id = str(fake.uuid4())
    suppliers = _gen_suppliers(random.randint(num_suppliers_lb, num_suppliers_ub))
    total_rating, reviews = _gen_reviews(random.randint(num_reviews_lb, num_reviews_ub), product_id, customers)
    price_history = _gen_price_history(price_lb, price_ub, num_price_entries_lb, num_price_entries_ub, date_lb)

    return {
        'id': product_id,
        'schema_version': 1,
        'description': fake.text(max_nb_chars=150),
        'brand': fake.bothify(text="???"),
        'suppliers': suppliers,
        'primary_supplier': random.choice(suppliers),
        'iva': random.choice([6, 13, 23]),
        'sale_price': price_history[-1]['price'],
        'purchase_price': round(random.uniform(purchase_price_lb, purchase_price_ub), 2),
        'price_history': price_history,
        'reviews': reviews,
        'average_rating': total_rating / len(reviews),
        'num_reviews': len(reviews),
        'total_rating': total_rating,
    }
