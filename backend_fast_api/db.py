import oracledb
from typing import List, Dict

# Database connection settings
# DB_USER = "C##admin"
# DB_PASSWORD = "admin"
# DB_HOST = "localhost"
# DB_PORT = "1521"
# DB_SERVICE = "XE"

# Database connection settings
DB_USER = "admin"
DB_PASSWORD = "mypassword"
DB_HOST = "localhost"
DB_PORT = "1521"
DB_SERVICE = "XEPDB1"

# DEI Database connection settings
# DB_USER = "admin"
# DB_PASSWORD = "admin"
# DB_HOST = "vsgate-s1.dei.isep.ipp.pt"
# DB_PORT = "10983"
# DB_SERVICE = "XEPDB1"

def get_db_connection():
    return oracledb.connect_async(
        user=DB_USER,
        password=DB_PASSWORD,
        dsn=f"{DB_HOST}:{DB_PORT}/{DB_SERVICE}"
    )


async def fetch_all_rows(query: str, params: Dict = None) -> List[Dict]:
    connection = None
    cursor = None

    try:
        connection = await get_db_connection()
        cursor = connection.cursor()

        if params:
            await cursor.execute(query, params)
        else:
            await cursor.execute(query)

        rows = await cursor.fetchall()
        columns = [col[0] for col in cursor.description]
        result = [dict(zip(columns, row)) for row in rows]
        return result

    except oracledb.Error as e:
        print(f"Error: {e}")
        return []

    finally:
        if cursor is not None:
            cursor.close()
        if connection is not None:
            await connection.close()


async def insert_data(query: str, params: Dict):
    connection = None
    cursor = None

    try:
        connection = await get_db_connection()
        cursor = connection.cursor()

        await cursor.execute(query, params)
        await connection.commit()

    except oracledb.Error as e:
        print(f"Error: {e}")
        await connection.rollback()

    finally:
        if cursor is not None:
            cursor.close()
        if connection is not None:
            await connection.close()


async def insert_data_begin():
    try:
        connection = await get_db_connection()
        cursor = connection.cursor()
        return connection, cursor

    except oracledb.Error as e:
        print(f"Error: {e}")


async def insert_data_commit(connection, cursor):
    try:
        await connection.commit()

    except oracledb.Error as e:
        print(f"Error: {e}")
        await connection.rollback()

    finally:
        if cursor is not None:
            cursor.close()
        if connection is not None:
            await connection.close()
