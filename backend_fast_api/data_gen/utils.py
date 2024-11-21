from data_gen.main_gen import fake


def gen_address():
    return {
        'country': fake.country(),
        'city': fake.city(),
        'street': fake.street_address(),
        'postal_code': fake.postcode(),
    }