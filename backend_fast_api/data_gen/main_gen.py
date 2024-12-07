import json
from datetime import datetime

from faker import Faker

from data_gen.customers_gen import gen_customers
from data_gen.orders_gen import gen_orders
from data_gen.products_gen import gen_products
from data_gen.services_gen import gen_services
from data_gen.warehouses_gen import gen_warehouses

fake = Faker()

# GLOBAL
DATE_LOWER_BOUND = datetime(2024, 1, 1)
DATE_UPPER_BOUND = datetime(2024, 11, 30)

# CUSTOMERS
CUSTOMERS_TO_GEN = 3000

# WAREHOUSES
WAREHOUSES_TO_GEN = 10
WAREHOUSE_CAPACITY_LB = 5000
WAREHOUSE_CAPACITY_UB = 10000

# items
NUM_SUPPLIERS_LB = 1
NUM_SUPPLIERS_UB = 5
NUM_REVIEWS_LB = 1
NUM_REVIEWS_UB = 20
PRICE_LB = 10
PRICE_UB = 200
NUM_PRICE_ENTRIES_LB = 1
NUM_PRICE_ENTRIES_UB = 5
PURCHASE_PRICE_LB = 50
PURCHASE_PRICE_UB = 70

# PRODUCTS
PRODUCTS_TO_GEN = 2000

# SERVICES
SERVICES_TO_GEN = 400

# ORDERS
ORDERS_TO_GEN = 40000

if __name__ == '__main__':
    customers = gen_customers(CUSTOMERS_TO_GEN, DATE_LOWER_BOUND, DATE_UPPER_BOUND)
    warehouses = gen_warehouses(WAREHOUSES_TO_GEN, WAREHOUSE_CAPACITY_LB, WAREHOUSE_CAPACITY_UB)
    products = gen_products(PRODUCTS_TO_GEN, customers, warehouses, NUM_SUPPLIERS_LB, NUM_SUPPLIERS_UB, NUM_REVIEWS_LB,
                            NUM_REVIEWS_UB, PRICE_LB, PRICE_UB, NUM_PRICE_ENTRIES_LB, NUM_PRICE_ENTRIES_UB,
                            DATE_LOWER_BOUND, PURCHASE_PRICE_LB, PURCHASE_PRICE_UB)

    services = gen_services(SERVICES_TO_GEN, customers, NUM_SUPPLIERS_LB, NUM_SUPPLIERS_UB, NUM_REVIEWS_LB,
                            NUM_REVIEWS_UB, PRICE_LB, PRICE_UB, NUM_PRICE_ENTRIES_LB, NUM_PRICE_ENTRIES_UB,
                            DATE_LOWER_BOUND, PURCHASE_PRICE_LB, PURCHASE_PRICE_UB)

    orders = gen_orders(ORDERS_TO_GEN, customers, products, services, DATE_UPPER_BOUND)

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

    with open('out/services.json', 'w') as file:
        json.dump(services, file, indent=2)

    with open('out/orders.json', 'w') as file:
        json.dump(orders, file, indent=2)
