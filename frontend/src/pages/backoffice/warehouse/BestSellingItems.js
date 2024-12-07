import React, {useState, useEffect} from 'react';
import {getBestSellingItems} from '../../../services/itemService';
import {FaTrophy, FaMedal} from 'react-icons/fa';
import PageVisitTracker from '../../common/PageVisitTracker';

const BestSellingItems = () => {
    const [bestSellingItems, setBestSellingItems] = useState([]);
    const [selectedItemId, setSelectedItemId] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        const fetchBestSellingItems = async () => {
            try {
                setLoading(true);
                const items = await getBestSellingItems();
                console.log(items)
                setBestSellingItems(items);
            } catch (err) {
                setError('Error fetching best-selling items.');
                console.error(err);
            } finally {
                setLoading(false);
            }
        };

        fetchBestSellingItems();
    }, []);

    const handleItemClick = (itemId) => {
        setSelectedItemId((prevId) => (prevId === itemId ? null : itemId));
    };

    const getMedalIcon = (index) => {
        if (index === 0) return <FaMedal className="text-yellow-500" title="Gold Medal"/>;
        if (index === 1) return <FaMedal className="text-gray-500" title="Silver Medal"/>;
        if (index === 2) return <FaMedal className="text-orange-400" title="Bronze Medal"/>;
        return null;
    };

    return (
        <div className="p-6">
            <PageVisitTracker/>

            {/* Header */}
            <header className="flex flex-col items-start bg-white shadow-md p-4 rounded-md">
                <h1 className="text-2xl font-bold text-gray-700 flex items-center gap-2">
                    <FaTrophy className="text-yellow-500" /> The 5 Best-Selling Items
                </h1>
            </header>

            {loading && <p>Loading items...</p>}
            {error && <p className="text-red-500">{error}</p>}
            {!loading && !error && (
                <section className="my-6 bg-white p-4 rounded-md shadow-md">
                    <ul className="mt-4 space-y-3">
                        {bestSellingItems.map((item, index) => (
                            <li
                                key={item.id}
                                className="bg-gray-100 p-4 rounded-lg shadow-md hover:bg-gray-200 transition cursor-pointer"
                            >
                                <div
                                    className="flex justify-between items-center"
                                    onClick={() => handleItemClick(item.id)}
                                >
                                    <div className="flex items-center gap-2">
                                        {getMedalIcon(index)}
                                        <p className="text-sm font-medium text-gray-800">{item.name}</p>
                                    </div>
                                    <p className="text-sm text-blue-500 font-semibold">
                                        {selectedItemId === item.id ? 'Hide Details' : 'View Details'}
                                    </p>
                                </div>
                                {/* Item Details */}
                                {selectedItemId === item.id && (
                                    <div className="mt-4 bg-gray-50 p-4 rounded-lg border border-gray-200">
                                        <h5 className="text-sm font-semibold text-gray-700">Suppliers:</h5>
                                        <ul className="mt-2 space-y-1">
                                            {item.suppliers.map((supplier, index) => (
                                                <li key={index} className="text-sm text-gray-700">
                                                    - {supplier}
                                                </li>
                                            ))}
                                        </ul>
                                        <p className="mt-4 text-sm text-gray-700">
                                            <strong>Purchase Counter:</strong> {item.purchaseCounter}
                                        </p>
                                    </div>
                                )}
                            </li>
                        ))}
                        {bestSellingItems.length === 0 && (
                            <p className="text-sm text-green-600">No best-selling items available.</p>
                        )}
                    </ul>
                </section>
            )}
        </div>
    );
};

export default BestSellingItems;
