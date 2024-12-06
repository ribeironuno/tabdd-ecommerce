import datetime
from typing import List

from exceptions import *
from repositories import order_repository

page_size = 10
page_amount = 2


async def get_order(public_id: str):
    order = await order_repository.get_by_public_id(public_id)

    if order is None:
        raise ItemNotFoundException(public_id)

    return order


async def get_customer_orders(account_id: str, page: int):
    orders = await order_repository.get_by_account_id(account_id, page, page_size, page_amount)

    if orders is None:
        raise ItemNotFoundException(account_id)

    return _paginate(orders)


async def get_orders(
        page: int,
        purchase_start_date=None,
        purchase_end_date=None,
        prep_time_comparison_op=None,
        prep_time_comparison_val=None,
        prep_time_comparison_unit=None,
        del_time_comparison_op=None,
        del_time_comparison_val=None,
        del_time_comparison_unit=None,
):
    if purchase_start_date is not None and purchase_end_date is not None:
        purchase_start_date = datetime.datetime.strptime(purchase_start_date, "%d-%m-%Y").date()
        purchase_end_date = datetime.datetime.strptime(purchase_end_date, "%d-%m-%Y").date()


    orders = await order_repository.get_all(page, page_size, page_amount, purchase_start_date, purchase_end_date,
                                            prep_time_comparison_op, prep_time_comparison_val, prep_time_comparison_unit,
                                            del_time_comparison_op, del_time_comparison_val, del_time_comparison_unit)

    if orders is None:
        raise ItemNotFoundException("")

    return _paginate(orders)


def _paginate(orders: List):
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


async def get_top_products_monthly_trends():
    trends = await order_repository.get_top_products_monthly_trends()

    if not trends:
        raise ItemNotFoundException("No sales trends found for the past 6 months.")

    return trends
