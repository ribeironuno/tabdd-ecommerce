import datetime
import uuid
from typing import List

from controllers.dtos.auth_dtos import Address
from controllers.dtos.order_dtos import CreateOrderDto, OrderStatus
from exceptions import *
from repositories import order_repository, customer_repository, voucher_repository

page_size = 10
page_amount = 2


async def get_order(public_id: str):
    order = await order_repository.get_by_public_id(public_id)

    if order is None:
        raise NotFoundException(public_id)

    return order


async def get_customer_orders(customer_id: int, page: int):
    orders = await order_repository.get_by_customer_id(customer_id, page)

    if orders is None:
        raise NotFoundException(account_id)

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


    orders = await order_repository.get_all(page, purchase_start_date, purchase_end_date,
                                            prep_time_comparison_op, prep_time_comparison_val, prep_time_comparison_unit,
                                            del_time_comparison_op, del_time_comparison_val, del_time_comparison_unit)

    if orders is None:
        raise NotFoundException("")

    return _paginate(orders)


def _paginate(orders: List):
    slices = []
    index = 0

    while index < len(orders):
        if len(orders) - index <= page_size:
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


async def validate_voucher(voucher_id: int, costumer_id: str):
    result = await voucher_repository.get_voucher(voucher_id, costumer_id)

    return result


async def create_order(create_order: CreateOrderDto):
    # Find customer by account ID
    customer = await customer_repository.get_by_account_id(create_order.account_id)
    if customer is None:
        raise NotFoundException("customer not found with id " + str(create_order.account_id))

    order = {}
    order['public_id'] = uuid.uuid4().bytes
    order['created_at'] = datetime.datetime.now()

    # Create delivery address
    delivery_address = {
        'country': create_order.delivery_address.country,
        'city': create_order.delivery_address.city,
        'street': create_order.delivery_address.street,
        'postal_code': create_order.delivery_address.postal_code
    }
    order['delivery_address'] = delivery_address

    order['total'] = create_order.total
    order['discount'] = create_order.discount
    order['shipping_fee'] = create_order.shipping_fee
    order['shipping_code'] = None
    order['status'] = 'ACCEPTED'
    order['preparation_time_h'] = 2
    order['delivery_time_h'] = 24

    # Step 3: Add items
    order['items'] = []
    for item in create_order.order_items:
        order_item = {
            'item_id': uuid.uuid4().bytes,
            'name': item.name,
            'quantity': item.quantity,
            'unit_sale_price': item.unit_sale_price
        }
        order['items'].append(order_item)

    # Step 4: Add logs
    order['logs'] = []
    initial_log = {
        'location': delivery_address,
        'created_at': datetime.datetime.now(),
        'author': 'WAREHOUSE',
        'order_status': 'ACCEPTED',
        'notes': 'Order created successfully'
    }
    order['logs'].append(initial_log)

    await order_repository.create(order, customer_id=customer['id'], voucher_id=create_order.voucher_id)
