from exceptions import *
from repositories import order_repository


async def get_order(public_id: str):
    order = await order_repository.get_by_public_id(public_id)

    if order is None:
        raise ItemNotFoundException(public_id)

    return order

async def get_orders(account_id: str):
    orders = await order_repository.get_by_account_id(account_id)

    if orders is None:
        raise ItemNotFoundException(account_id)

    return orders