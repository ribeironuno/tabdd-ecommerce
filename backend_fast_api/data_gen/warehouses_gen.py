import random

from faker import Faker

from data_gen.common import gen_address

fake = Faker()


def _gen_warehouse(capacity_lb: int, capacity_ub: int):
    return {
        'id': str(fake.uuid4()),
        'schema_version': 1,
        'code': fake.bothify(text="???"),
        'name': "Warehouse " + fake.name(),
        'location': gen_address(),
        'capacity': random.randint(capacity_lb, capacity_ub),
    }


def gen_warehouses(amount_to_gen: int, capacity_lb: int, capacity_ub: int):
    warehouses = []

    for _ in range(amount_to_gen):
        warehouses.append(_gen_warehouse(capacity_lb, capacity_ub))

    return warehouses
