from typing import Dict

from fastapi import APIRouter

from services import customer_service

customer_router = APIRouter()


@customer_router.get("/voucher/{voucher_id}", response_model=Dict)
async def get_customer_voucher(voucher_id: str):
    return await customer_service.get_customer_voucher(voucher_id)
