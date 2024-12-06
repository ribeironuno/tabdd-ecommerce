import uuid
from typing import List, Optional

import oracledb

from controllers.dtos.order_dtos import OrderStatus, OrderLogAuthor
from db import fetch_all_rows, insert_data_begin, insert_data_commit

page_size = 10
page_amount = 2

query_get_by_public_id = """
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
            oi.ITEM_ID AS OI_ITEM_ID,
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
        WHERE o.PUBLIC_ID = :public_id
"""


def _extract_log_and_item_from_row(row):
    order_item = {k[3:].lower(): v for k, v in row.items() if k.startswith("OI_")}
    order_item["item_id"] = str(uuid.UUID(bytes=order_item["item_id"]))

    order_log = {k[3:].lower(): v for k, v in row.items() if k.startswith("OL_")}
    order_log["location"] = {k[5:].lower(): v for k, v in row.items() if k.startswith("OLAD_")}

    return order_item, order_log


async def get_by_public_id(public_id: str) -> dict | None:
    public_id = uuid.UUID(public_id).bytes
    query = query_get_by_public_id
    params = {"public_id": public_id}
    query_result = await fetch_all_rows(query, params)

    if not query_result:
        return None

    order_items, order_logs = [], []
    order_logs_ids, order_items_ids = set(), set()

    for row in query_result:
        order_item, order_log = _extract_log_and_item_from_row(row)

        if order_item["item_id"] not in order_items_ids:
            order_items_ids.add(order_item["item_id"])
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


query_get_by_account_id = """
        SELECT PUBLIC_ID, CREATED_AT, SHIPPING_CODE, TOTAL, STATUS 
        FROM ORDERS o
        INNER JOIN CUSTOMERS c ON c.ID = o.CUSTOMER_ID
        WHERE c.ACCOUNT_ID = :account_id
        ORDER BY o.CREATED_AT DESC
        OFFSET :offset ROWS FETCH NEXT :limit ROWS ONLY
"""


async def get_by_account_id(account_id: str, page: int, page_size: int, page_amount: int) -> List[dict] | None:
    account_id = uuid.UUID(account_id).bytes
    query = query_get_by_account_id
    offset = page_size * (page - 1)

    params = {'account_id': account_id, 'offset': offset, 'limit': page_size * page_amount}
    return await _get_orders(query, params, False)


query_get_all = """
    SELECT PUBLIC_ID, CREATED_AT, SHIPPING_CODE, TOTAL, STATUS, ACCOUNT_ID, PREPARATION_TIME_H, DELIVERY_TIME_H
    FROM ORDERS o
    INNER JOIN CUSTOMERS c ON c.ID = o.CUSTOMER_ID
    {purchase_interval_filter}
    {prep_time_filter}
    {del_time_filter}
    ORDER BY o.CREATED_AT DESC
    OFFSET :offset ROWS FETCH NEXT :limit ROWS ONLY
"""


def build_purchase_interval_query(purchase_start_date, purchase_end_date, params):
    if purchase_start_date is not None and purchase_end_date is not None:
        subquery = "WHERE o.CREATED_AT >= :purchase_start_date AND o.CREATED_AT <= :purchase_end_date"
        params['purchase_start_date'] = purchase_start_date
        params['purchase_end_date'] = purchase_end_date
    else:
        subquery = ""

    return subquery, params


def build_prep_time_query(head_string, comparison_op, comparison_val, comparison_unit, params):
    multiplier = 1

    if comparison_unit == 'd':
        multiplier = 24

    if comparison_op is not None and comparison_val is not None and comparison_unit is not None:
        subquery = head_string + "o.preparation_time_h " + comparison_op + " " + str(int(comparison_val) * multiplier)
    else:
        subquery = ""

    return subquery, params


def build_del_time_query(head_string, comparison_op, comparison_val, comparison_unit, params):
    multiplier = 1

    if comparison_unit == 'd':
        multiplier = 24

    if comparison_op is not None and comparison_val is not None and comparison_unit is not None:
        subquery = head_string + "o.delivery_time_h " + comparison_op + " " + str(int(comparison_val) * multiplier)
    else:
        subquery = ""

    return subquery, params


async def get_all(
        page: int,
        page_size: int,
        page_amount: int,
        purchase_start_date=None,
        purchase_end_date=None,
        prep_time_comparison_op=None,
        prep_time_comparison_val=None,
        prep_time_comparison_unit=None,
        del_time_comparison_op=None,
        del_time_comparison_val=None,
        del_time_comparison_unit=None,
) -> List[dict] | None:
    query = query_get_all
    offset = page_size * (page - 1)
    params = {'offset': offset, 'limit': page_size * page_amount}

    # build query with filters
    sub_query_1, params = build_purchase_interval_query(purchase_start_date, purchase_end_date, params)

    if sub_query_1 == "":
        head_string = "WHERE "
    else:
        head_string = "AND "

    sub_query_2, params = build_prep_time_query(head_string, prep_time_comparison_op, prep_time_comparison_val,
                                                prep_time_comparison_unit, params)

    if sub_query_1 and sub_query_2 == "":
        head_string = "WHERE "
    else:
        head_string = "AND "

    sub_query_3, params = build_del_time_query(head_string,del_time_comparison_op, del_time_comparison_val,
                                               del_time_comparison_unit,
                                               params)

    query = query.format(purchase_interval_filter=sub_query_1, prep_time_filter=sub_query_2,
                         del_time_filter=sub_query_3)

    print(query)
    return await _get_orders(query, params, True)


async def _get_orders(query, params, account_id):
    query_result = await fetch_all_rows(query, params)

    if not query_result:
        return None

    results = []

    for row in query_result:
        row = {k.lower(): v for k, v in row.items()}
        row["public_id"] = str(uuid.UUID(bytes=row["public_id"]))
        if account_id: row["account_id"] = str(uuid.UUID(bytes=row["account_id"]))
        row["status"] = str(OrderStatus.get_status_by_number(row["status"]))
        results.append(row)

    return results


query_products_purchased_by_most_vouchers = """
    SELECT ot.ITEM_ID        AS item_id,
           ot.NAME           AS item_name,
           COUNT(ot.ITEM_ID) AS item_count
    FROM ORDERS o
             JOIN ORDER_ITEMS ot ON o.ID = ot.ORDER_ID
    WHERE o.CUSTOMER_ID = :customer_id
    GROUP BY ot.ITEM_ID, ot.NAME
    ORDER BY item_count DESC
    OFFSET :offset ROWS FETCH NEXT :limit ROWS ONLY
"""


async def get_items_purchased_by_customer(customer_id: str, current_page: int) -> Optional[List[dict]]:
    # Calculate the offset based on the current page
    offset = current_page * page_size

    params = {
        'customer_id': customer_id,
        'offset': offset,
        'limit': page_size,
    }

    query_result = await fetch_all_rows(query_products_purchased_by_most_vouchers, params)

    if not query_result:
        return []

    results = []
    for row in query_result:
        row = {k.lower(): v for k, v in row.items()}
        row["item_id"] = str(uuid.UUID(bytes=row["item_id"]))
        results.append(row)

    return results


query_create_order = """
        INSERT INTO ORDERS(
            ID, PUBLIC_ID, CUSTOMER_ID, CREATED_AT, SHIPPING_CODE, VOUCHER_ID, TOTAL, DISCOUNT, SHIPPING_FEE, STATUS, 
            COUNTRY, CITY, STREET, POSTAL_CODE, PREPARATION_TIME_H, DELIVERY_TIME_H
        ) VALUES (
            ORDERS_SEQ.nextval, :public_id, :customer_id, :created_at, :shipping_code, :voucher_id, :total, :discount, 
            :shipping_fee, :status, :country, :city, :street, :postal_code, :preparation_time_h, :delivery_time_h
        ) RETURNING ID INTO :order_id
"""

query_create_order_item = """
    INSERT INTO ORDER_ITEMS(ID, ITEM_ID, ORDER_ID, NAME, QUANTITY, UNIT_SALE_PRICE) VALUES 
    (ORDER_ITEMS_SEQ.nextval, :item_id, :order_id, :name, :quantity, :unit_sale_price)
"""
query_create_order_log = """
    INSERT INTO ORDER_LOGS(ID, ORDER_ID, CREATED_AT, AUTHOR, ORDER_STATUS, NOTES, COUNTRY, CITY, STREET, POSTAL_CODE) 
    VALUES (ORDER_LOGS_SEQ.nextval, :order_id, :created_at, :author, :order_status, :notes, :country, :city, :street, :postal_code)
"""


async def create(order: dict, customer_id: int, voucher_id: int):
    connection, cursor = await insert_data_begin()

    order_id = cursor.var(oracledb.NUMBER, outconverter=int)
    address = order['delivery_address']
    params = {'public_id': order['public_id'], 'customer_id': customer_id, 'created_at': order['created_at'],
              'shipping_code': order['shipping_code'], 'voucher_id': voucher_id, 'total': order['total'],
              'discount': order['discount'], 'shipping_fee': order['shipping_fee'],
              'status': OrderStatus[order['status']].value, 'country': address['country'], 'city': address['city'],
              'street': address['street'], 'postal_code': address['postal_code'], 'order_id': order_id,
              'preparation_time_h': order['preparation_time_h'], 'delivery_time_h': order['delivery_time_h']}

    await cursor.execute(query_create_order, params)
    order_id = order_id.getvalue()[0]

    for log in order['logs']:
        location = log['location']
        params = {'order_id': order_id, 'created_at': log['created_at'], 'author': OrderLogAuthor[log['author']].value,
                  'order_status': OrderStatus[log['order_status']].value, 'notes': log['notes'],
                  'country': location['country'],
                  'city': location['city'], 'street': location['street'], 'postal_code': location['postal_code']}

        await cursor.execute(query_create_order_log, params)

    for item in order['items']:
        params = {'item_id': item['item_id'], 'order_id': order_id, 'name': item['name'], 'quantity': item['quantity'],
                  'unit_sale_price': item['unit_sale_price']}

        await cursor.execute(query_create_order_item, params)

    await insert_data_commit(connection, cursor)


query_monthly_purchases_volume = """
    SELECT 
        EXTRACT(MONTH FROM o.CREATED_AT) AS purchase_month,
        oi.ITEM_ID AS product_id,
        oi.NAME AS product_name,
        SUM(oi.QUANTITY) AS total_quantity
    FROM ORDERS o
    JOIN ORDER_ITEMS oi ON o.ID = oi.ORDER_ID
    JOIN WAREHOUSE_PRODUCT_STOCK wps ON oi.ITEM_ID = wps.PRODUCT_ID
    WHERE wps.live_stock >= wps.min_stock * 1.5
      AND EXTRACT(YEAR FROM o.CREATED_AT) = 2024
    GROUP BY EXTRACT(MONTH FROM o.CREATED_AT), oi.ITEM_ID, oi.NAME
    ORDER BY purchase_month, total_quantity DESC
"""


async def get_monthly_purchases_volume() -> Optional[List[dict]]:
    query_result = await fetch_all_rows(query_monthly_purchases_volume, {})

    if not query_result:
        return []

    results = []

    print(query_result)
    for row in query_result:
        results.append({
            "purchase_month": row["PURCHASE_MONTH"],
            "product_id": str(uuid.UUID(bytes=row["PRODUCT_ID"])),
            "product_name": row["PRODUCT_NAME"],
            "total_quantity": row["TOTAL_QUANTITY"],
        })

    return results


query_top_products_monthly_trends = """
    WITH recent_orders AS (
        SELECT oi.item_id,
               oi.name AS product_name,
               TO_CHAR(o.created_at, 'YYYY-MM') AS sale_month,
               SUM(COALESCE(oi.quantity, 0)) AS total_quantity_sold,
               SUM(COALESCE(oi.quantity, 0) * oi.unit_sale_price) AS total_sales
        FROM orders o
        JOIN order_items oi ON o.id = oi.order_id
        WHERE o.created_at >= ADD_MONTHS(TRUNC(SYSDATE, 'MM'), -6) -- Past 6 months
        GROUP BY oi.item_id, oi.name, TO_CHAR(o.created_at, 'YYYY-MM')
    ),
    top_products AS (
        SELECT item_id,
               product_name,
               SUM(total_quantity_sold) AS overall_quantity_sold
        FROM recent_orders
        GROUP BY item_id, product_name
        ORDER BY overall_quantity_sold DESC
        FETCH FIRST 5 ROWS ONLY -- Top 5 products
    )
    SELECT rp.sale_month,
           tp.product_name,
           rp.total_quantity_sold,
           rp.total_sales
    FROM recent_orders rp
    JOIN top_products tp ON rp.item_id = tp.item_id
    ORDER BY rp.sale_month, tp.product_name
"""


async def get_top_products_monthly_trends():
    query_result = await fetch_all_rows(query_top_products_monthly_trends, {})

    if not query_result:
        return []

    print(query_result)

    results = []
    for row in query_result:
        results.append({
            "sale_month": row["SALE_MONTH"],
            "product_name": row["PRODUCT_NAME"],
            "total_quantity_sold": row["TOTAL_QUANTITY_SOLD"],
            "total_sales": row["TOTAL_SALES"],
        })

    return results
