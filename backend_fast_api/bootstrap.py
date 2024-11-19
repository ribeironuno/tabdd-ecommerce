import asyncio
import json
import uuid
from datetime import datetime

import bcrypt

from repositories import backoffice_user_repository, customer_repository, order_repository


def get_hashed_password(password: str):
    pwd_bytes = password.encode('utf-8')
    salt = bcrypt.gensalt()
    return bcrypt.hashpw(pwd_bytes, salt)


async def bootstrap():
    # with open('bootstrap_data/backoffice_users.json', 'r') as file:
    #     data = json.load(file)
    #
    # for backoffice_user in data:
    #     hashed_pwd = get_hashed_password(backoffice_user['password'])
    #     await backoffice_user_repository.create(backoffice_user['email'], hashed_pwd)
    #
    # with open('bootstrap_data/customers.json', 'r') as file:
    #     data = json.load(file)
    #
    # for customer in data:
    #     hashed_pwd = get_hashed_password(customer['password'])
    #     address = customer['address']
    #     await customer_repository.create(uuid.UUID(customer['account_id']).bytes, customer['vat_number'],
    #                                      customer['name'], customer['code'], customer['email'], hashed_pwd,
    #                                      datetime.strptime(customer['acceptance_date'], "%Y-%m-%dT%H:%M:%S.%f"),
    #                                      customer['loyalty_points'], address['country'], address['city'],
    #                                      address['street'], address['postal_code'])

    with open('bootstrap_data/orders.json', 'r') as file:
        data = json.load(file)

    for order in data:
        order['public_id'] = uuid.UUID(order['public_id']).bytes
        order['created_at'] = datetime.strptime(order['created_at'], "%Y-%m-%dT%H:%M:%S.%f")
        voucher_id = None

        for log in order['logs']:
            log['created_at'] = datetime.strptime(log['created_at'], "%Y-%m-%dT%H:%M:%S.%f")

        if order['voucher'] is not None:
            order['voucher']['public_id'] = uuid.UUID(order['voucher']['public_id']).bytes
            order['voucher']['expires_at'] = datetime.strptime(order['voucher']['expires_at'], "%Y-%m-%dT%H:%M:%S.%f")
            voucher_id = await customer_repository.create_voucher(order['voucher'], 175)

        await order_repository.create(order, 175, voucher_id)
        break

    # with open('bootstrap_data/products.json', 'r') as file:
    #     data = json.load(file)
    #
    # for product in data:
    #     await product_repository.create(product)


if __name__ == "__main__":
    asyncio.run(bootstrap())
