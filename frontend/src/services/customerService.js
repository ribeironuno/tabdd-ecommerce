import axios from "axios";
import config from "../config";

const CUSTOMER_URL = config.CUSTOMER_URL;

export const getUserHighNumberVouchers = async () => {
    const response = await axios.get(
        `${CUSTOMER_URL}/customers/high-number-vouchers`
    );
    return response.data;
};

export const getPurchasedItems = async (id, page, size) => {
    const response = await axios.get(
        `${CUSTOMER_URL}/customers/${id}/items-purchased?page=${page}&size=${size}`
    );
    return response.data;
};
