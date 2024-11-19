import uuid
from typing import List

from db import fetch_all_rows, insert_data_begin, insert_data_commit

query_get_order_by_customer_id_and_public_id = """
       SELECT 
            o.PUBLIC_ID AS O_PUBLIC_ID,
            o.CREATED_AT AS O_CREATED_AT, 
            O.SHIPPING_CODE AS O_SHIPPING_CODE,
            o.VOUCHER_ID AS O_VOUCHER_ID,
            o.TOTAL AS O_TOTAL,
            o.DISCOUNT AS O_DISCOUNT,
            o.SHIPPING_FEE AS O_SHIPPING_FEE,
            o.STATUS AS O_STATUS,
            o.COUNTRY AS AD_COUNTRY,
            o.CITY AS AD_CITY,
            o.STREET AS AD_STREET,
            o.POSTAL_CODE AS AD_POSTAL_CODE,
            oi.PRODUCT_ID AS OI_PRODUCT_ID,
            oi.NAME AS OI_NAME,
            oi.QUANTITY AS OI_QUANTITY,
            oi.UNIT_SALE_PRICE AS OI_UNIT_SALE_PRICE,
            ol.ID AS OL_ID,
            ol.AUTHOR AS OL_AUTHOR,
            ol.ORDER_STATUS AS OL_ORDER_STATUS,
            ol.CREATED_AT AS OL_CREATED_AT,
            ol.NOTES AS OL_NOTES,
            ol.COUNTRY AS OLAD_COUNTRY,
            ol.CITY AS OLAD_CITY,
            ol.STREET AS OLAD_STREET,
            ol.POSTAL_CODE AS OLAD_POSTAL_CODE
        FROM ORDERS o
        INNER JOIN ORDER_LOGS ol ON o.ID = ol.ORDER_ID
        INNER JOIN ORDER_ITEMS oi ON o.ID = oi.ORDER_ID
        WHERE o.PUBLIC_ID = :public_id AND o.CUSTOMER_ID = :customer_id
"""


def _extract_log_and_item_from_row(row):
    order_item = {k[3:].lower(): v for k, v in row.items() if k.startswith("OI_")}
    order_item["public_id"] = str(uuid.UUID(bytes=order_item["public_id"]))

    order_log = {k[3:].lower(): v for k, v in row.items() if k.startswith("OL_")}
    order_log["location"] = {k[5:].lower(): v for k, v in row.items() if k.startswith("OLAD_")}

    return order_item, order_log


async def get_order_by_customer_id_and_public_id(customer_id: int, public_id: str) -> dict | None:
    public_id = uuid.UUID(public_id).bytes

    query = query_get_order_by_customer_id_and_public_id
    params = {"public_id": public_id, "customer_id": customer_id}
    query_result = await fetch_all_rows(query, params)

    if not query_result:
        return None

    order_items, order_logs = [], []
    order_logs_ids, order_items_ids = set(), set()

    for row in query_result:
        order_item, order_log = _extract_log_and_item_from_row(row)

        if order_item["public_id"] not in order_items_ids:
            order_items_ids.add(order_item["public_id"])
            order_items.append(order_item)

        if order_log["id"] not in order_logs_ids:
            order_logs_ids.add(order_log["id"])
            order_logs.append(order_log)

    order = {k[2:].lower(): v for k, v in query_result[0].items() if k.startswith("O_")}
    order["delivery_address"] = {k[3:].lower(): v for k, v in query_result[0].items() if k.startswith("AD_")}
    order["public_id"] = str(uuid.UUID(bytes=order["public_id"]))
    order["order_items"] = order_items
    order["order_logs"] = order_logs

    return order


create_order_query = """
        INSERT INTO ORDERS(
            ID, PUBLIC_ID, CUSTOMER_ID, CREATED_AT, SHIPPING_CODE, VOUCHER_ID, TOTAL, DISCOUNT, SHIPPING_FEE, STATUS, 
            COUNTRY, CITY, STREET, POSTAL_CODE
        ) VALUES (
            ORDERS_SEQ.nextval, :public_id, :customer_id, :created_at, :shipping_code, :voucher_id, :total, :discount, 
            :shipping_fee, :status, :country, :city, :street, :postal_code
        )
"""

create_order_item_query = """
    INSERT INTO ORDER_ITEMS(ID, PRODUCT_ID, ORDER_ID, NAME, QUANTITY, UNIT_SALE_PRICE) VALUES (ORDER_ITEMS_SEQ.nextval,
    :product_id, :order_id, :name, :quantity, :unit_sale_price
    )
"""



async def create(order: dict, order_items: List[dict], order_logs: List[dict]):
    connection, cursor = await insert_data_begin()

    params = {'public_id': order['public_id'], 'customer_id': order['customer_id'], 'created_at': order['created_at'],
              'shipping_code': order['shipping_code'], 'voucher_id': order['voucher_id'], 'total': order['total'],
              'discount': order['discount'], 'shipping_fee': order['shipping_fee'], 'status': order['status'],
              'country': order['country'], 'city': order['city'], 'street': order['street'],
              'postal_code': order['postal_code']}

    result = await cursor.execute(create_order_query, params)
    print(result)

    await insert_data_commit(connection, cursor)
