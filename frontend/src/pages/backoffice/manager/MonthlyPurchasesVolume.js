import React, {useEffect, useState} from 'react';
import 'chart.js/auto';
import {getMonthlyPurchasesVolume} from '../../../services/orderService';
import PageVisitTracker from "../../common/PageVisitTracker";

const MonthlyPurchasesVolume = () => {
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [groupedPurchasesVolume, setGroupedPurchasesVolume] = useState({});

    const groupByProduct = (data) => {
        return data.reduce((acc, item) => {
            const product = item.product_name;
            if (!acc[product]) {
                acc[product] = [];
            }
            acc[product].push({
                month: item.purchase_month,
                total_quantity: item.total_quantity,
            });
            return acc;
        }, {});
    };

    const fetchPurchasesVolume = async () => {
        setLoading(true);
        setError(null);

        try {
            const data = await getMonthlyPurchasesVolume();
            const groupedData = groupByProduct(data);
            setGroupedPurchasesVolume(groupedData);
        } catch (err) {
            console.error(err);
            setError('Failed to load monthly purchases volume.');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchPurchasesVolume();
    }, []);

    if (loading) return <div className="text-center p-4">Loading...</div>;
    if (error) return <div className="text-center p-4 text-red-500">Error: {error}</div>;

    return (
        <div className="p-6">
            <PageVisitTracker/>

            {/* Header */}
            <header className="flex flex-col items-start bg-white shadow-md p-4 rounded-md">
                <h1 className="text-2xl font-bold text-gray-700">
                    Monthly purchases volume (2024)
                </h1>
                <h3 className="text-lg font-bold text-gray-500 mt-2">
                    For products stored in warehouses where stock is at least 50% above the minimum.
                </h3>
            </header>


            <section className="my-6">
                {Object.keys(groupedPurchasesVolume).length > 0 ? (
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                        {Object.entries(groupedPurchasesVolume).map(([product, purchases]) => (
                            <div
                                key={product}
                                className="bg-white p-4 rounded-md shadow-md hover:shadow-lg transition-shadow duration-200"
                            >
                                <h3 className="text-lg font-semibold text-gray-800 mb-4 border-b pb-2">
                                    {product}
                                </h3>
                                <table className="w-full text-left text-sm text-gray-700">
                                    <thead>
                                    <tr className="border-b text-gray-600">
                                        <th className="py-2">Month</th>
                                        <th className="py-2">Total Quantity</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    {purchases.map((purchase, index) => (
                                        <tr key={index} className="border-b">
                                            <td className="py-2">{purchase.month}</td>
                                            <td className="py-2">{purchase.total_quantity}</td>
                                        </tr>
                                    ))}
                                    </tbody>
                                </table>
                            </div>
                        ))}
                    </div>
                ) : (
                    <div className="text-center p-4 bg-white shadow-md rounded-md">
                        No purchases volume found for this year.
                    </div>
                )}
            </section>
        </div>
    );
};

export default MonthlyPurchasesVolume;
