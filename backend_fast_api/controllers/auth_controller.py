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
    if not user:
        user = {"account_id": "N/A"}
    return JSONResponse(content={"access_token": token, "token_type": "bearer", "user_id": user['account_id']})


@auth_router.post("/register", response_model=Dict)
async def register(register_data: RegisterCustomerDto):
    await auth_service.register_customer(register_data)
    token = await auth_service.authenticate(
        LoginDto(email=register_data.email, password=register_data.password, role="customer"))
    return JSONResponse(content={"access_token": token, "token_type": "bearer"})
