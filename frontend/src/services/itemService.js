import axios from 'axios';
import config from "../config";

const ITEMS_URL = config.PRODUCTS_URL;

export const getPaginatedProducts = async (page, size) => {
    const response = await axios.get(`${ITEMS_URL}/items/products/getAll`, {
        params: { page, size },
    });
    return response.data;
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

export const getAllProductsByCategory = async (category, page, size) => {
    try {
        const response = await axios.get(`${ITEMS_URL}/items/products/getAll/${category}`,{
            params: { page, size },
        });
        return response.data;
    } catch (error) {
        console.error('Error fetching product by category:', error);
        throw error;
    }
};

export const getPaginatedServices = async (page, size) => {
    const response = await axios.get(`${ITEMS_URL}/items/services/getAll`, {
        params: { page, size },
    });
    return response.data;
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

export const getProductReviews = async (id) => {
    try {
        const response = await axios.get(`${ITEMS_URL}/reviews/product/${id}`);
        return response.data;
    } catch (error) {
        console.error('Error fetching all reviews:', error);
        throw error;    }
};

export const getServiceReviews = async (id) => {
    try {
        const response = await axios.get(`${ITEMS_URL}/reviews/service/${id}`);
        return response.data;
    } catch (error) {
        console.error('Error fetching all reviews:', error);
        throw error;    }
};

export const getBestSellingItems = async () => {
    try {
        const response = await axios.get(`${ITEMS_URL}/items/getBestSelling`);
        return response.data;
    } catch (error) {
        console.error('Error fetching best-selling items:', error);
        throw error;
    }
};

export const getMostVotedItems = async () => {
    try {
        const response = await axios.get(`${ITEMS_URL}/items/getMostVoted`);
        return response.data;
    } catch (error) {
        console.error('Error fetching most voted items:', error);
        throw error;
    }
};

export const getProductsStocks = async () => {
    const response = await axios.get(`${ITEMS_URL}/items/products/stocks`);
    return response.data;
};