import axios from 'axios';
import User from "../domain/User";
import config from "../config";

const CUSTOMER_URL = config.CUSTOMER_URL;

const API_URL = 'https://backend-url.com/api';

export const login = async (email, password) => {
    try {
        const response = await axios.post(`${API_URL}/login`, {email, password});
        const {token, email, role} = response.data;

        localStorage.setItem('token', token);

        return new User(email, role, token);

    } catch (error) {
        console.error('Error during login:', error);
        throw error;
    }
};
