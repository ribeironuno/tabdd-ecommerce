import datetime

from faker import Faker

from common import gen_address

fake = Faker()


def _gen_customer(time_stamp_lb: datetime, time_stamp_ub: datetime):
    account_id = str(fake.uuid4())
    vat_number = fake.unique.bothify(text="#########")

    return {
        'account_id': account_id,
        'vat_number': vat_number,
        'name': fake.name(),
        'code': "CUST" + vat_number + "-" + account_id[0:5],
        'email': fake.unique.email(),
        'password': "secretpassword",
        'acceptance_date': fake.date_time_between(start_date=time_stamp_lb, end_date=time_stamp_ub),
        'loyalty_points': 0,
        'address': gen_address()
    }


def gen_customers(amount_to_gen: int, time_stamp_lb: datetime, time_stamp_ub: datetime):
    customers = []

    for _ in range(amount_to_gen):
        customers.append(_gen_customer(time_stamp_lb, time_stamp_ub))

    return customers
