from exceptions import *
from repositories import order_repository

page_size = 10
page_amount = 2


async def get_order(public_id: str):
    order = await order_repository.get_by_public_id(public_id)

    if order is None:
        raise ItemNotFoundException(public_id)

    return order


async def get_orders(account_id: str, page: int):
    orders = await order_repository.get_by_account_id(account_id, page, page_size, page_amount)

    if orders is None:
        raise ItemNotFoundException(account_id)

    slices = []
    index = 0

    while index < len(orders):
        if len(orders) - (index + 1) <= page_size:
            slices.append(orders[index:])
            break

        slices.append(orders[index: index + page_size])
        index += page_size

    return slices


async def get_items_purchased_by_customer(customer_id: int, page: int):
    result = await order_repository.get_items_purchased_by_customer(customer_id, page)

    return result


async def get_monthly_purchases_volume():
    result = await order_repository.get_monthly_purchases_volume()

    return result
