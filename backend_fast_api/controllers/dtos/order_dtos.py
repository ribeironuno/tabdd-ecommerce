from enum import Enum, auto
from typing import List

from pydantic import BaseModel

from controllers.dtos.auth_dtos import Address


class OrderLogAuthor(Enum):
    WAREHOUSE = auto()
    DELIVERY_SERVICE = auto()


class OrderStatus(Enum):
    ACCEPTED = auto()
    IN_PREPARATION = auto()
    SENT = auto()
    IN_TRANSIT = auto()
    DELIVERED = auto()
    SUSPENDED = auto()

    def get_status_by_number(number):
        for status in OrderStatus:
            if status.value == number:
                return status
        return None


class OrderDto(BaseModel):
    voucher_id: str | None
    total: float
    discount: float
    shipping_fee: float
    delivery_address: Address
    order_items: List['OrderItemDto']


class CreateOrderDto(BaseModel):
    voucher_id: int | None = None
    account_id: str
    total: float
    discount: float
    shipping_fee: float
    delivery_address: Address
    order_items: List['OrderItemDto']


class OrderItemDto(BaseModel):
    public_id: str
    name: str
    quantity: int
    unit_sale_price: float


class ValidateVoucherDto(BaseModel):
    voucher_id: int
    account_id: str
