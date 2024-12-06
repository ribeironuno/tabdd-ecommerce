from db import fetch_all_rows, insert_data

query_get_by_email = "SELECT * FROM BACKOFFICE_USERS WHERE EMAIL = :email"


async def get_by_email(email: str):
    query = query_get_by_email
    params = {"email": email}

    query_result = await fetch_all_rows(query, params)

    if not query_result:
        return None

    query_result = query_result[0]
    query_result = {k.lower(): v for k, v in query_result.items()}
    return query_result


query_get_by_account_id = "SELECT * from CUSTOMERS where ACCOUNT_ID = :acc_id;"


async def get_by_acc_id(id: str):
    query = query_get_by_account_id
    params = {"acc_id": id}

    query_result = await fetch_all_rows(query, params)

    if not query_result:
        return None

    query_result = query_result[0]
    query_result = {k.lower(): v for k, v in query_result.items()}
    return query_result


query_create = """
        INSERT INTO BACKOFFICE_USERS (ID, EMAIL, PASSWORD) VALUES (BACKOFFICE_USERS_SEQ.nextval, :email, :password)
"""


async def create(email: str, password: bytes):
    query = query_create
    params = {"email": email, "password": password.decode('utf-8')}
    return await insert_data(query, params)
