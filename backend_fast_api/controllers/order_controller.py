from typing import Dict

from fastapi import APIRouter

from services import order_service

orders_router = APIRouter()


@orders_router.get("/{account_id}/{order_public_id}", response_model=Dict)
async def get_customer_order(account_id: str, order_public_id: str):
    return await order_service.get_customer_order(account_id, order_public_id)
