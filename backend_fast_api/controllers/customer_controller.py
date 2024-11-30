from typing import Dict, List

from fastapi import APIRouter

from services import customer_service
from services import order_service

customer_router = APIRouter()


@customer_router.get("/voucher/{voucher_id}", response_model=Dict)
async def get_customer_voucher(voucher_id: str):
    return await customer_service.get_customer_voucher(voucher_id)


@customer_router.get("/high-number-vouchers", response_model=Dict)
async def get_customer_with_most_voucher():
    return await customer_service.get_customer_with_most_voucher()


@customer_router.get("/{customer_id}/items-purchased", response_model=List)
async def get_customer_with_most_voucher(customer_id: int, page: int):
    return await order_service.get_items_purchased_by_customer(customer_id, page)
