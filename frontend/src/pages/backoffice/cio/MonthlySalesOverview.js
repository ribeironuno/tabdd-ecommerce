import React, { useState, useEffect } from "react";
import { getMonthlySalesData } from "../../../services/orderService";
import { FaBoxOpen, FaChevronDown, FaChevronUp } from "react-icons/fa";

const ProductSalesOverview = () => {
    const [salesData, setSalesData] = useState([]);
    const [expandedProduct, setExpandedProduct] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        const fetchSalesData = async () => {
            try {
                setLoading(true);
                const data = await getMonthlySalesData();
                setSalesData(data);
            } catch (err) {
                setError("Error fetching sales data.");
                console.error(err);
            } finally {
                setLoading(false);
            }
        };

        fetchSalesData();
    }, []);

    const handleProductClick = (productName) => {
        setExpandedProduct((prevProduct) =>
            prevProduct === productName ? null : productName
        );
    };

    const groupedByProduct = salesData.reduce((acc, entry) => {
        const { product_name, sale_month, total_quantity_sold, total_sales } = entry;
        if (!acc[product_name]) {
            acc[product_name] = [];
        }
        acc[product_name].push({ sale_month, total_quantity_sold, total_sales });
        return acc;
    }, {});

    return (
        <div className="p-6">
            {/* Header */}
            <header className="flex flex-col items-start bg-white shadow-md p-4 rounded-md">
                <h1 className="text-2xl font-bold text-gray-700 flex items-center gap-2">
                    <FaBoxOpen className="text-blue-500" /> Product Sales Overview
                </h1>
                <h3 className="text-lg font-bold text-gray-500 mt-2">
                    Monthly sales trends for the 5 best-selling products over the past 6 months.
                </h3>
            </header>

            {/* Loading and Error Messages */}
            {loading && <p>Loading sales data...</p>}
            {error && <p className="text-red-500">{error}</p>}

            {/* Product Sales Data */}
            {!loading && !error && (
                <section className="my-6 bg-white p-4 rounded-md shadow-md">
                    <ul className="mt-4 space-y-3">
                        {Object.entries(groupedByProduct).map(([productName, sales]) => (
                            <li
                                key={productName}
                                className="bg-gray-100 p-4 rounded-lg shadow-md hover:bg-gray-200 transition cursor-pointer"
                            >
                                <div
                                    className="flex justify-between items-center"
                                    onClick={() => handleProductClick(productName)}
                                >
                                    <p className="text-lg font-medium text-gray-800">{productName}</p>
                                    {expandedProduct === productName ? (
                                        <FaChevronUp className="text-gray-500" />
                                    ) : (
                                        <FaChevronDown className="text-gray-500" />
                                    )}
                                </div>
                                {/* Monthly Sales Details */}
                                {expandedProduct === productName && (
                                    <div className="mt-4 bg-gray-50 p-4 rounded-lg border border-gray-200">
                                        <h5 className="text-sm font-semibold text-gray-700">Monthly Sales:</h5>
                                        <ul className="mt-2 space-y-1">
                                            {sales.map((sale, index) => (
                                                <li key={index} className="text-sm text-gray-700">
                                                    - {sale.sale_month}: {sale.total_quantity_sold} units sold,
                                                    ${sale.total_sales.toFixed(2)} total sales
                                                </li>
                                            ))}
                                        </ul>
                                    </div>
                                )}
                            </li>
                        ))}
                        {Object.keys(groupedByProduct).length === 0 && (
                            <p className="text-sm text-green-600">No sales data available.</p>
                        )}
                    </ul>
                </section>
            )}
        </div>
    );
};

export default ProductSalesOverview;
