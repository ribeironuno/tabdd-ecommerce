import axios from 'axios';
import config from "../config";

const ITEMS_URL = config.PRODUCTS_URL;

export const getAllProducts = async () => {
    try {
        const response = await axios.get(`${ITEMS_URL}/items/products/getAll`);
        return response.data;
    } catch (error) {
        console.error('Error during products fetch:', error);
        throw error;
    }
};

export const getProductById = async (productId) => {
    try {
        const response = await axios.get(`${ITEMS_URL}/items/products/${productId}`);
        return response.data;
    } catch (error) {
        console.error('Error fetching product by ID:', error);
        throw error;
    }
};

export const getAllProductsByCategory = async (category) => {
    try {
        const response = await axios.get(`${ITEMS_URL}/items/products/getAll/${category}`);
        return response.data;
    } catch (error) {
        console.error('Error fetching product by category:', error);
        throw error;
    }
};

export const getAllServices = async () => {
    try {
        const response = await axios.get(`${ITEMS_URL}/items/services/getAll`);
        return response.data;
    } catch (error) {
        console.error('Error during services fetch:', error);
        throw error;
    }
};

export const getServiceById = async (serviceId) => {
    try {
        const response = await axios.get(`${ITEMS_URL}/items/services/${serviceId}`);
        return response.data;
    } catch (error) {
        console.error('Error fetching service by ID:', error);
        throw error;
    }
};

export const getProductsMinStock = async () => {
    try {
        const response = await axios.get(`${ITEMS_URL}/items/products/minStock`);
        return response.data;
    } catch (error) {
        console.error('Error fetching service by ID:', error);
        throw error;
    }
};