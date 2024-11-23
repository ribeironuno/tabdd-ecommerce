import axios from 'axios';
import config from "../config";

const ANALYTICS_URL = config.ANALYTICS_URL;

export const getYearStatistics = async (year) => {
    try {
        const response = await axios.get(
            `${ANALYTICS_URL}/analytics/statistics/year/total-metrics?year=${year}`
        );
        const data = response.data;
        if (!data.weeklyVisits) {
            data.weeklyVisits = [];
        }
        return data;
    } catch (error) {
        console.error('Error fetching year statistics:', error);
        throw error;
    }
};

export const getGeoLocations = async () => {
    try {
        const response = await axios.get(
            `${ANALYTICS_URL}/analytics/statistics/geo-visits`
        );
        return response.data;
    } catch (error) {
        console.error('Error fetching year statistics:', error);
        throw error;
    }
};

export const getTopPagesByUserTopPages = async (page, size) => {
    try {
        const response = await axios.get(
            `${ANALYTICS_URL}/analytics/statistics/page/most-popular?page=${page}&size=${size}`
        );
        return response.data;
    } catch (error) {
        console.error('Error fetching year statistics:', error);
        throw error;
    }
};


export const getTopPagesByUserAbandonment = async (page, size) => {
    try {
        const response = await axios.get(
            `${ANALYTICS_URL}/analytics/statistics/page/most-abandonment?page=${page}&size=${size}`
        );
        return response.data;
    } catch (error) {
        console.error('Error getMostAbandonment statistics:', error);
        throw error;
    }
};

export const getTopPagesByHelpButtonClicks = async (page, size) => {
    try {
        const response = await axios.get(
            `${ANALYTICS_URL}/analytics/statistics/page/help-button-clicks?page=${page}&size=${size}`
        );
        return response.data;
    } catch (error) {
        console.error('Error fetching year statistics:', error);
        throw error;
    }
};

export const registerVisit = async (data) => {
    try {
        const response = await axios.post(
            `${ANALYTICS_URL}/analytics/page/visit`,
            data
        );
        return response.data;
    } catch (error) {
        console.error('Error fetching year statistics:', error);
        throw error;
    }
};

export const registerUserAction = async (data) => {
    try {
        const response = await axios.post(
            `${ANALYTICS_URL}/analytics/page/action`,
            data
        );
        return response.data;
    } catch (error) {
        console.error('Error fetching year statistics:', error);
        throw error;
    }
};