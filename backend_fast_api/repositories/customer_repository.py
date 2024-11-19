import uuid
from datetime import datetime

from db import fetch_all_rows, insert_data


async def _exec_get_by_query(query, params):
    query_result = await fetch_all_rows(query, params)

    if not query_result:
        return None

    query_result = query_result[0]
    query_result = {k.lower(): v for k, v in query_result.items()}
    query_result["account_id"] = str(uuid.UUID(bytes=query_result["account_id"]))

    return query_result


query_get_by_account_id = "SELECT * FROM CUSTOMERS WHERE ACCOUNT_ID = :account_id"


async def get_by_account_id(account_id: str) -> dict | None:
    account_id = uuid.UUID(account_id).bytes
    query = query_get_by_account_id
    params = {"account_id": account_id}

    return await _exec_get_by_query(query, params)


query_get_by_email = "SELECT * FROM CUSTOMERS WHERE EMAIL = :email"


async def get_by_email(email: str) -> dict | None:
    query = query_get_by_email
    params = {"email": email}

    return await _exec_get_by_query(query, params)


query_create = """
        INSERT INTO customers (
            ID,
            ACCOUNT_ID,
            VAT_NUMBER,
            NAME,
            CODE,
            EMAIL,
            PASSWORD,
            ACCEPTANCE_DATE,
            LOYALTY_POINTS,
            COUNTRY,
            CITY,
            STREET,
            POSTAL_CODE
        ) VALUES (
            CUSTOMERS_SEQ.NEXTVAL,
            :account_id,
            :vat_number,
            :name,
            :code,
            :email,
            :password,
            :acceptance_date,
            :loyalty_points,
            :country,
            :city,
            :street,
            :postal_code 
        )
"""


async def create(account_id: bytes, vat_number: str, name: str, code: str, email: str, password: bytes,
                 acceptance_date: datetime, loyalty_points: int, country: str, city: str, street: str,
                 postal_code: str):
    query = query_create
    params = {"account_id": account_id, "vat_number": vat_number, "name": name, "code": code, "email": email,
              "password": password.decode('utf-8'), "acceptance_date": acceptance_date,
              "loyalty_points": loyalty_points, "country": country, "city": city, "street": street,
              "postal_code": postal_code}

    print(params)

    return await insert_data(query, params)
