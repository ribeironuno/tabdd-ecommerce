import uuid
from datetime import datetime

import bcrypt

from auth_utils import new_jwt
from controllers.dtos.auth_dtos import LoginDto, RegisterCustomerDto
from exceptions import AuthException, ConflictException
from repositories import customer_repository, backoffice_user_repository


async def authenticate(login_data: LoginDto):
    if login_data.role == "customer":
        user = await customer_repository.get_by_email(login_data.email)
    else:
        user = await backoffice_user_repository.get_by_email(login_data.email)

    if user is None:
        raise AuthException

    pwd_bytes = login_data.password.encode('utf-8')

    if not bcrypt.checkpw(pwd_bytes, user["password"].encode('utf-8')):
        raise AuthException

    if login_data.role == "customer":
        return new_jwt({"role": "ROLE_CUSTOMER", "id": user["id"]})

    return new_jwt({"role": "ROLE_BACKOFFICE", "id": user["id"]})


async def register_customer(register_data: RegisterCustomerDto):
    customer = await customer_repository.get_by_email(register_data.email)

    if customer is not None:
        raise ConflictException("email already registered")

    account_id = uuid.uuid4().bytes
    code = "CUST" + register_data.vat_number + "-" + str(uuid.UUID(bytes=account_id))[0:5]
    acceptance_date = datetime.now()
    loyalty_points = 0

    pwd_bytes = register_data.password.encode('utf-8')
    salt = bcrypt.gensalt()
    hashed = bcrypt.hashpw(pwd_bytes, salt)

    return await customer_repository.create(
        {"account_id": account_id, "vat_number": register_data.vat_number, "name": register_data.name,
         "code": code, "email": register_data.email, "password": hashed,
         "acceptance_date": acceptance_date, "loyalty_points": loyalty_points,
         "address": {"country": register_data.address.country,
                     "city": register_data.address.city,
                     "street": register_data.address.street,
                     "postal_code": register_data.address.postal_code, }})
