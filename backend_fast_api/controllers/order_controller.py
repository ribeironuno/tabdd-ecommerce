from numbers import Number
from typing import Dict, List

from fastapi import APIRouter
from oracledb.base_impl import NUMBER

from controllers.dtos.order_dtos import CreateOrderDto, ValidateVoucherDto
from services import order_service

order_router = APIRouter()


@order_router.post("/create-order", response_model={})
async def create_order(create_order: CreateOrderDto):
    return await order_service.create_order(create_order)


@order_router.post("/validate-voucher", response_model=int)
async def is_voucher_valid(validateVoucherDto: ValidateVoucherDto):
    return await order_service.validate_voucher(validateVoucherDto.voucher_id, validateVoucherDto.account_id)


# US15: As Manager, I want information about the monthly purchases volume for products stored in warehouses where
# stock is at least 50% above the minimum, for the year 2018.
@order_router.post("/monthly-purchases-volume", response_model=List)
async def get_volume_purchases():
    return await order_service.get_monthly_purchases_volume()


@order_router.get("/{public_id}", response_model=Dict)
async def get_order(public_id: str):
    return await order_service.get_order(public_id)


@order_router.get("/customer/{account_id}", response_model=List)
async def get_customer_orders(account_id: str, page: int):
    return await order_service.get_customer_orders(account_id, page)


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
    return await order_service.get_orders(page, purchase_start_date, purchase_end_date, prep_time_op, prep_time_val,
                                          prep_time_unit, del_time_op, del_time_val, del_time_unit)
