import uuid

from db import insert_data

query_create = """
    INSERT INTO PRODUCTS(ID, PUBLIC_ID, NAME) VALUES (PRODUCTS_SEQ.nextval, :public_id, :name)
"""


async def create(name: str):
    public_id = uuid.uuid4().bytes
    query = query_create
    params = {"public_id": public_id, "name": name}
    return await insert_data(query, params)
