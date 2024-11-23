import axios from 'axios';
import config from "../config";

const ITEMS_URL = config.PRODUCTS_URL;

export const addItem = async (customerId, product) => {
    try {
        const response = await axios.post(`${ITEMS_URL}/shoppingCarts/addItem?customerId=${customerId}`, product);
        return response.data;
    } catch (error) {
        console.error('Error during products fetch:', error);
        throw error;
    }
};