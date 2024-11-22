import random

from faker import Faker

from data_gen.common import gen_item

fake = Faker()

service_names = ["House Cleaning", "Lawn Mowing", "Pet Grooming", "Car Washing", "Catering Services", "Event Planning",
                 "Tutoring Services", "Personal Training", "Yoga Classes", "Gardening Services", "Babysitting",
                 "Dog Walking", "Home Painting", "Interior Decorating", "Moving Assistance", "Pest Control",
                 "Laundry Services", "Window Cleaning", "Furniture Assembly", "Meal Prep Services", "Grocery Delivery",
                 "Pool Cleaning", "Snow Removal", "Wedding Planning", "Makeup Artistry", "Hair Styling",
                 "Massage Therapy", "Photography Services", "Plumbing Repairs", "Electrical Services"]


def _gen_service(customers: list[dict], num_suppliers_lb: int, num_suppliers_ub: int,
                 num_reviews_lb: int, num_reviews_ub: int, price_lb: float, price_ub: float, num_price_entries_lb: int,
                 num_price_entries_ub: int, date_lb, purchase_price_lb: float, purchase_price_ub: float):
    generic_item = gen_item(customers, num_suppliers_lb, num_suppliers_ub, num_reviews_lb, num_reviews_ub, price_lb,
                            price_ub, num_price_entries_lb, num_price_entries_ub, date_lb, purchase_price_lb,
                            purchase_price_ub)

    generic_item['name'] = random.choice(service_names) + " Ref. " + fake.bothify(text="###")
    generic_item['max_exec_hours'] = random.randint(1, 8)
    generic_item['duration'] = random.randint(1, 3)
    generic_item['employee'] = fake.name()

    return generic_item


def gen_services(amount_to_gen: int, customers: list[dict], num_suppliers_lb: int, num_suppliers_ub: int,
                 num_reviews_lb: int, num_reviews_ub: int, price_lb: float, price_ub: float,
                 num_price_entries_lb: int, num_price_entries_ub: int, date_lb, purchase_price_lb: float,
                 purchase_price_ub: float):
    services = []

    for _ in range(amount_to_gen):
        services.append(_gen_service(customers, num_suppliers_lb, num_suppliers_ub, num_reviews_lb, num_reviews_ub,
                                     price_lb, price_ub, num_price_entries_lb, num_price_entries_ub, date_lb,
                                     purchase_price_lb,
                                     purchase_price_ub))

    return services
