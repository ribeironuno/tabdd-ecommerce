import uuid

from db import insert_data, fetch_all_rows

query_get_voucher = """
    SELECT v.VALUE
    FROM VOUCHERS v
    WHERE v.CUSTOMER_ID = (SELECT c.ID FROM CUSTOMERS c WHERE c.ACCOUNT_ID = :customer_id)
      AND v.EXPIRES_AT > CURRENT_DATE
      AND v.ID = :voucher_id
      AND v.USED = 0
"""


async def get_voucher(voucher_id: int, customer_id: str):
    params = {'customer_id': uuid.UUID(customer_id).bytes, 'voucher_id': voucher_id}
    query_result = await fetch_all_rows(query_get_voucher, params)

    # Debugging logs (remove in production)
    if not query_result:
        print(f"No voucher found for customer_id={customer_id} and voucher_id={voucher_id}")

    return query_result[0]['VALUE'] if query_result else -1
