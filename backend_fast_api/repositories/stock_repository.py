import uuid

from db import insert_data

query_create = """
    INSERT INTO WAREHOUSE_PRODUCT_STOCK(PRODUCT_ID, WAREHOUSE_CODE, LIVE_STOCK, STOCK, MIN_STOCK) 
    VALUES (:product_id, :warehouse_code, :live_stock, :stock, :min_stock)
"""


async def create(stock: dict):
    query = query_create
    params = {'product_id': stock['product_id'], 'warehouse_code': stock['warehouse_code'],
              'live_stock': stock['live_stock'], 'stock': stock['stock'], 'min_stock': stock['min_stock']}
    return await insert_data(query, params)
