import axios from "axios";
import config from "../config";

const CUSTOMER_URL = config.CUSTOMER_URL;

export const getCustomerOrders = async (token, page) => {
  const response = await axios.get(
    `${CUSTOMER_URL}/orders/customer/b28a2653-7d4b-4d3b-928b-964da763b5d0?page=${page}`
  );
  return response.data;
};

export const getOrder = async (token, id) => {
  const response = await axios.get(`${CUSTOMER_URL}/orders/${id}`);
  return response.data;
};

export const getOrders = async (token, page) => {
  const response = await axios.get(`${CUSTOMER_URL}/orders?page=${page}`);
  return response.data;
};

export const getMonthlyPurchasesVolume = async () => {
  const response = await axios.get(
      `${CUSTOMER_URL}/orders/monthly-purchases-volume`
  );
  return response.data;
};

export const getMonthlySalesData = async () => {
  const response = await axios.get(`${CUSTOMER_URL}/orders/top-products-monthly-trends`);
  return response.data;
};