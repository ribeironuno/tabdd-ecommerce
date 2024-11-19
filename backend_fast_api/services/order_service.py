from exceptions import *
from repositories import customer_repository
from repositories import order_repository

async def get_customer_order(account_id: str, order_public_id: str):
    customer = await customer_repository.get_by_account_id(account_id)

    if customer is None:
        raise ItemNotFoundException(account_id)

    order = await order_repository.get_order_by_customer_id_and_public_id(customer['id'], order_public_id)

    if order is None:
        raise ItemNotFoundException(order_public_id)

    return order


# if __name__ == "__main__":
#     print("Fetching all rows from the database...")
#     result = get_customer_order("273a2d3d-b1a0-4806-817e-50edf3a83192", "6c6dc9e6-b4c1-421f-b4ee-ea7e99824ed9")
#     if result:
#         print("Fetched rows:", result)
#     else:
#         print("No data found or error occurred.")


