from typing import Dict, List

from fastapi import APIRouter

from services import order_service

order_router = APIRouter()


# US15: As Manager, I want information about the monthly purchases volume for products stored in warehouses where
# stock is at least 50% above the minimum, for the year 2018.
@order_router.get("/monthly-purchases-volume", response_model=List)
async def get_volume_purchases():
    return await order_service.get_monthly_purchases_volume()


@order_router.get("/{public_id}", response_model=Dict)
async def get_order(public_id: str):
    return await order_service.get_order(public_id)


@order_router.get("/user/{account_id}", response_model=List)
async def get_user_orders(account_id: str, page: int):
    return await order_service.get_orders(account_id, page)
