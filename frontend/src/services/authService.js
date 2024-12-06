import axios from "axios";
import config from "../config";

const CUSTOMER_URL = config.CUSTOMER_URL;

export const login = async (email, password, role) => {
  const response = await axios.post(`${CUSTOMER_URL}/auth/login`, {
    email,
    password,
    role,
  });

  return response.data.access_token;
};

export const register = async (data) => {
  const response = await axios.post(`${CUSTOMER_URL}/auth/register`, data);
  return response.data.access_token;
};
