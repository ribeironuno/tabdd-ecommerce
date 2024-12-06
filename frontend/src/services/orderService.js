import axios from "axios";
import config from "../config";

const CUSTOMER_URL = config.CUSTOMER_URL;

export const getCustomerOrders = async (token, page) => {
  const response = await axios.get(
    `${CUSTOMER_URL}/orders/customer?page=${page}`,
    { headers: { auth: JSON.parse(localStorage.getItem("token")) } }
  );
  return response.data;
};

export const getOrder = async (token, id) => {
  const response = await axios.get(`${CUSTOMER_URL}/orders/order/${id}`);
  return response.data;
};

export const getOrders = async (
  token,
  page,
  purchase_start_date,
  purchase_end_date,
  prep_time_op,
  prep_time_val,
  prep_time_unit,
  del_time_op,
  del_time_val,
  del_time_unit
) => {
  const queryParams = [];

  if (purchase_start_date && purchase_end_date) {
    queryParams.push(`purchase_start_date=${purchase_start_date}`);
    queryParams.push(`purchase_end_date=${purchase_end_date}`);
  }

  if (prep_time_op && prep_time_val && prep_time_unit) {
    queryParams.push(`prep_time_op=${prep_time_op}`);
    queryParams.push(`prep_time_val=${prep_time_val}`);
    queryParams.push(`prep_time_unit=${prep_time_unit}`);
  }

  if (del_time_op && del_time_val && del_time_unit) {
    queryParams.push(`del_time_op=${del_time_op}`);
    queryParams.push(`del_time_val=${del_time_val}`);
    queryParams.push(`del_time_unit=${del_time_unit}`);
  }

  const queryString = queryParams.join("&");

  console.log(`${CUSTOMER_URL}/orders?page=${page}&${queryString}`);

  const response = await axios.get(`
    ${CUSTOMER_URL}/orders?page=${page}&${queryString}`);

  console.log(response);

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