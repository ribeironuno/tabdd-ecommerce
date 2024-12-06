from pydantic import BaseModel


class LoginDto(BaseModel):
    email: str
    password: str
    role: str


class RegisterCustomerDto(BaseModel):
    vat_number: str
    name: str
    email: str
    password: str
    address: 'Address'


class Address(BaseModel):
    country: str
    city: str
    street: str
    postal_code: str
