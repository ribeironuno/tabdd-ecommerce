from fastapi import FastAPI, Request
from controllers import order_controller, auth_controller, customer_controller
from exceptions import *

app = FastAPI()

app.add_exception_handler(Exception, global_exception_handler)
app.add_exception_handler(ItemNotFoundException, item_not_found_exception_handler)
app.add_exception_handler(ConflictException, conflict_exception_handler)
app.include_router(order_controller.order_router, prefix="/orders")
app.include_router(auth_controller.auth_router, prefix="/auth")
app.include_router(customer_controller.customer_router, prefix="/customers")
