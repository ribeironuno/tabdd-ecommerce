import uuid

from repositories import customer_repository


async def get_customer_voucher(public_id: str):
    query_result = await customer_repository.get_voucher_by_public_id(public_id)

    query_result = {k.lower(): v for k, v in query_result.items()}
    query_result["public_id"] = str(uuid.UUID(bytes=query_result["public_id"]))
    query_result["expires_at"] = query_result["expires_at"].strftime("%Y/%m/%d, %H:%M:%S")
    query_result.pop("id")
    query_result.pop("customer_id")

    return query_result


async def get_customer_with_most_voucher():
    query_result = await customer_repository.get_customer_with_most_voucher()

    return query_result
