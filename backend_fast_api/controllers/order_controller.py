from numbers import Number
from typing import Dict, List

from fastapi import APIRouter
from oracledb.base_impl import NUMBER
from fastapi import APIRouter, Header

from controllers.dtos.order_dtos import CreateOrderDto, ValidateVoucherDto
from auth_utils import get_auth
from services import order_service

order_router = APIRouter()

comparison_dict = {
    "lower": "<",
    "higher": ">",
}


@order_router.post("/create-order", response_model={})
async def create_order(create_order: CreateOrderDto):
    return await order_service.create_order(create_order)


@order_router.post("/validate-voucher", response_model=int)
async def is_voucher_valid(validateVoucherDto: ValidateVoucherDto):
    return await order_service.validate_voucher(validateVoucherDto.voucher_id, validateVoucherDto.account_id)


# US15: As Manager, I want information about the monthly purchases volume for products stored in warehouses where
# stock is at least 50% above the minimum, for the year 2018.
@order_router.get("/monthly-purchases-volume", response_model=List)
async def get_volume_purchases():
    return await order_service.get_monthly_purchases_volume()


# US17: As CIO, I want to know the monthly sales trends for the 5 best-selling products over the past 6 months.
@order_router.get("/top-products-monthly-trends", response_model=List)
async def get_top_products_monthly_trends():
    return await order_service.get_top_products_monthly_trends()


@order_router.get("/order/{public_id}", response_model=Dict)
async def get_order(public_id: str):
    return await order_service.get_order(public_id)


@order_router.get("/customer", response_model=List)
async def get_customer_orders(page: int, auth: str = Header(...)):
    return await order_service.get_customer_orders(get_auth(auth), page)


@order_router.get("", response_model=List)
async def get_orders(
        page: int,
        purchase_start_date=None,
        purchase_end_date=None,
        prep_time_op=None,
        prep_time_val=None,
        prep_time_unit=None,
        del_time_op=None,
        del_time_val=None,
        del_time_unit=None,
):
    if prep_time_op is not None:
        prep_time_op = comparison_dict[prep_time_op]

    if del_time_op is not None:
        del_time_op = comparison_dict[del_time_op]

    return await order_service.get_orders(page, purchase_start_date, purchase_end_date, prep_time_op, prep_time_val,
                                          prep_time_unit, del_time_op, del_time_val, del_time_unit)
