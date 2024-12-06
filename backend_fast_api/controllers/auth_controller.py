from typing import Dict

from fastapi import APIRouter
from fastapi.responses import JSONResponse

from bootstrap import customers
from controllers.dtos.auth_dtos import RegisterCustomerDto, LoginDto
from repositories import customer_repository
from services import auth_service

auth_router = APIRouter()


@auth_router.post("/login", response_model=Dict)
async def login(login_data: LoginDto):
    token = await auth_service.authenticate(login_data)
    user = await customer_repository.get_by_email(login_data.email)
    return JSONResponse(content={"access_token": token, "token_type": "bearer", "user_id": user['account_id']})


@auth_router.post("/register")
async def register(register_data: RegisterCustomerDto):
    await auth_service.register_customer(register_data)
    return JSONResponse(status_code=200, content={})
