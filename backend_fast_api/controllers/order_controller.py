from typing import Dict, List

from fastapi import APIRouter

from services import order_service

order_router = APIRouter()


@order_router.get("/{public_id}", response_model=Dict)
async def get_order(public_id: str):
    return await order_service.get_order(public_id)


@order_router.get("/user/{account_id}", response_model=List)
async def get_user_orders(account_id: str, page: int):
    return await order_service.get_orders(account_id, page)
