import React, {useEffect, useState} from 'react';
import 'chart.js/auto';
import {
    getPurchasedItems,
    getUserHighNumberVouchers
} from '../../../services/customerService';
import PageVisitTracker from "../../common/PageVisitTracker";

const Dashboard = () => {
    const [customerInfo, setCustomerInfo] = useState(null);
    const [purchasedItems, setPurchasedItems] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    const [currentPage, setCurrentPage] = useState(0);
    const [sortByQuantity, setSortByQuantity] = useState(false);
    const pageSize = 10; // Adjust page size as needed

    const fetchPurchasedItems = async (customerId, page, sort = false) => {
        setLoading(true);
        setError(null);

        try {
            // Fetch the purchased items with pagination
            const purchases = await getPurchasedItems(customerId, page, pageSize);

            // Sort items if sortByQuantity is enabled
            if (sort) {
                purchases.sort((a, b) => b.item_count - a.item_count);
            }

            setPurchasedItems(purchases);
        } catch (err) {
            console.error(err);
            setError('Failed to load purchased items.');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        const fetchUserInfo = async () => {
            setLoading(true);
            setError(null);

            try {
                // Fetch the customer with the most vouchers
                const userInfo = await getUserHighNumberVouchers();
                setCustomerInfo(userInfo);

                // Fetch their purchased items
                fetchPurchasedItems(userInfo.ID, 0, sortByQuantity);
            } catch (err) {
                console.error(err);
                setError('Failed to load data. Please try again later.');
            } finally {
                setLoading(false);
            }
        };

        fetchUserInfo();
    }, []);

    useEffect(() => {
        if (customerInfo) {
            // Refetch items whenever page or sort changes
            fetchPurchasedItems(customerInfo.ID, currentPage, sortByQuantity);
        }
    }, [currentPage, sortByQuantity]);

    const handleSortToggle = () => {
        setSortByQuantity(prev => !prev);
    };

    if (loading) return <div className="text-center p-4">Loading...</div>;
    if (error) return <div className="text-center p-4 text-red-500">Error: {error}</div>;

    return (
        <div className="p-6">
            <PageVisitTracker/>

            {/* Header */}
            <header className="flex justify-between items-center bg-white shadow-md p-4 rounded-md">
                <h1 className="text-2xl font-bold text-gray-700">Customer with Highest Number of Vouchers Used</h1>
            </header>

            {/* Customer Info */}
            {customerInfo && (
                <div className="my-4 bg-white p-4 rounded-md shadow-md">
                    <h2 className="text-lg font-semibold text-gray-800">Name: {customerInfo.NAME}</h2>
                    <p className="text-gray-600">ID: {customerInfo.ID}</p>
                </div>
            )}

            {/* Purchased Items */}
            <section className="my-6 bg-white p-4 rounded-md shadow-md">
                <h2 className="text-lg mb-4 font-semibold text-gray-800">Products Purchased</h2>
                {purchasedItems ? (
                    <>
                        <table className="table-auto w-full text-left border-collapse border border-gray-300">
                            <thead>
                            <tr className="bg-gray-200">
                                <th className="border border-gray-300 px-4 py-2">Item ID</th>
                                <th className="border border-gray-300 px-4 py-2">Item Name</th>
                                <th className="border border-gray-300 px-4 py-2">Quantity Purchased</th>
                                <th className="border border-gray-300 px-4 py-2">Action</th>
                            </tr>
                            </thead>
                            <tbody>
                            {purchasedItems.length === 0 ? (
                                <tr>
                                    <td colSpan="4" className="text-center py-4">Não existem resultados</td>
                                </tr>
                            ) : (
                                purchasedItems.map(item => (
                                    <tr key={item.item_id} className="border-b border-gray-200">
                                        <td className="px-4 py-2">{item.item_id}</td>
                                        <td className="px-4 py-2">{item.item_name}</td>
                                        <td className="px-4 py-2">{item.item_count}</td>
                                        <td className="px-4 py-2">
                                            <a
                                                href={`/products/${item.item_id}`}
                                                target="_blank"
                                                rel="noopener noreferrer"
                                                className="text-blue-500 hover:underline"
                                            >
                                                View Product
                                            </a>
                                        </td>
                                    </tr>
                                ))
                            )}
                            </tbody>
                        </table>

                        {/* Pagination Controls */}
                        <div className="flex justify-end mt-4">
                            <button
                                onClick={() => setCurrentPage(prev => Math.max(prev - 1, 0))}
                                disabled={currentPage === 0}
                                className={`px-4 py-2 mx-2 rounded-md 
            ${currentPage === 0
                                    ? 'bg-gray-200 text-gray-400 cursor-not-allowed'
                                    : 'bg-blue-500 text-white hover:bg-blue-600'
                                }`}
                            >
                                Previous
                            </button>
                            <button
                                onClick={() => setCurrentPage(prev => prev + 1)}
                                disabled={purchasedItems.length === 0}
                                className={`px-4 py-2 rounded-md 
            ${purchasedItems.length === 0
                                    ? 'bg-gray-200 text-gray-400 cursor-not-allowed'
                                    : 'bg-blue-500 text-white hover:bg-blue-600'
                                }`}
                            >
                                Next
                            </button>
                        </div>
                    </>
                ) : (
                    <div className="text-center p-4">No purchased items found.</div>
                )}
            </section>
        </div>
    );
};

export default Dashboard;