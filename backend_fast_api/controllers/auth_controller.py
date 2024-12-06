from typing import Dict

from fastapi import APIRouter
from fastapi.responses import JSONResponse

from controllers.dtos.auth_dtos import RegisterCustomerDto, LoginDto
from services import auth_service

auth_router = APIRouter()


@auth_router.post("/login", response_model=Dict)
async def login(login_data: LoginDto):
    token = await auth_service.authenticate(login_data)
    return JSONResponse(content={"access_token": token, "token_type": "bearer"})


@auth_router.post("/register", response_model=Dict)
async def register(register_data: RegisterCustomerDto):
    await auth_service.register_customer(register_data)
    token = await auth_service.authenticate(
        LoginDto(email=register_data.email, password=register_data.password, role="customer"))
    return JSONResponse(content={"access_token": token, "token_type": "bearer"})
