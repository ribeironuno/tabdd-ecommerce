from fastapi import Request
from fastapi.responses import JSONResponse


async def global_exception_handler(request: Request, exc: Exception):
    return JSONResponse(
        status_code=500,
        content={"message": "Internal Server Error"},
    )


class ItemNotFoundException(Exception):
    def __init__(self, item_id: str):
        self.item_id = item_id


async def item_not_found_exception_handler(request: Request, exc: ItemNotFoundException):
    return JSONResponse(
        status_code=404,
        content={"message": f"Item with id {exc.item_id} not found"},
    )


class AuthException(Exception):
    def __init__(self, message="wrong credentials"):
        self.message = message


async def auth_exception_handler(request: Request, exc: AuthException):
    return JSONResponse(
        status_code=401,
        content={"message": exc.message}
    )


class ConflictException(Exception):
    def __init__(self, message: str):
        self.message = message


async def conflict_exception_handler(request: Request, exc: ConflictException):
    return JSONResponse(
        status_code=409,
        content={"message": exc.message}
    )