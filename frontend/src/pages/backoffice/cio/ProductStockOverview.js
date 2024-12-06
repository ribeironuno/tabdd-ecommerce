import React, { useState, useEffect } from "react";
import { FaWarehouse, FaChevronDown, FaChevronUp } from "react-icons/fa";
import { useNavigate } from "react-router-dom"; // Import useNavigate
import { getProductsStocks } from "../../../services/itemService";

const ProductStockOverview = () => {
    const [stockData, setStockData] = useState([]);
    const [expandedProduct, setExpandedProduct] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    const navigate = useNavigate(); // Initialize navigate function

    useEffect(() => {
        const fetchStockData = async () => {
            try {
                setLoading(true);
                const data = await getProductsStocks();
                setStockData(data);
            } catch (err) {
                setError("Error fetching stock data.");
                console.error(err);
            } finally {
                setLoading(false);
            }
        };

        fetchStockData();
    }, []);

    const handleProductClick = (productId) => {
        setExpandedProduct((prevProduct) =>
            prevProduct === productId ? null : productId
        );
    };

    const handleSeeProductClick = (productId) => {
        navigate(`/products/${productId}`); // Navigate to product page
    };

    const groupedByProduct = stockData.reduce((acc, entry) => {
        const { productId, warehouseCode, liveStock, stock, minStock } = entry;
        if (!acc[productId]) {
            acc[productId] = [];
        }
        acc[productId].push({ warehouseCode, liveStock, stock, minStock });
        return acc;
    }, {});

    return (
        <div className="p-6">
            {/* Header */}
            <header className="flex flex-col items-start bg-white shadow-md p-4 rounded-md">
                <h1 className="text-2xl font-bold text-gray-700 flex items-center gap-2">
                    <FaWarehouse className="text-blue-500" /> Product Stock Overview
                </h1>
                <h3 className="text-lg font-bold text-gray-500 mt-2">
                    Warehouse stock details for all products.
                </h3>
            </header>

            {/* Loading and Error Messages */}
            {loading && <p>Loading stock data...</p>}
            {error && <p className="text-red-500">{error}</p>}

            {/* Product Stock Data */}
            {!loading && !error && (
                <section className="my-6 bg-white p-4 rounded-md shadow-md">
                    <ul className="mt-4 space-y-3">
                        {Object.entries(groupedByProduct).map(([productId, stocks]) => (
                            <li
                                key={productId}
                                className="bg-gray-100 p-4 rounded-lg shadow-md hover:bg-gray-200 transition cursor-pointer"
                            >
                                <div
                                    className="flex justify-between items-center"
                                    onClick={() => handleProductClick(productId)}
                                >
                                    <p className="text-lg font-medium text-gray-800">{productId}</p>
                                    {expandedProduct === productId ? (
                                        <FaChevronUp className="text-gray-500" />
                                    ) : (
                                        <FaChevronDown className="text-gray-500" />
                                    )}
                                </div>
                                {/* Warehouse Stock Details */}
                                {expandedProduct === productId && (
                                    <div className="mt-4 bg-gray-50 p-4 rounded-lg border border-gray-200">
                                        <h5 className="text-sm font-semibold text-gray-700">
                                            Warehouse Stock Details:
                                        </h5>
                                        <ul className="mt-2 space-y-1">
                                            {stocks.map((stock, index) => (
                                                <li
                                                    key={index}
                                                    className="text-sm text-gray-700"
                                                >
                                                    <strong>Warehouse:</strong>{" "}
                                                    {stock.warehouseCode} <br />
                                                    <strong>Live Stock:</strong>{" "}
                                                    {stock.liveStock} <br />
                                                    <strong>Total Stock:</strong>{" "}
                                                    {stock.stock} <br />
                                                    <strong>Minimum Stock:</strong>{" "}
                                                    {stock.minStock}
                                                </li>
                                            ))}
                                        </ul>
                                        {/* See Product Button */}
                                        <button
                                            onClick={() => handleSeeProductClick(productId)}
                                            className="mt-4 bg-blue-500 text-white px-4 py-2 rounded-md hover:bg-blue-600 transition"
                                        >
                                            See Product
                                        </button>
                                    </div>
                                )}
                            </li>
                        ))}
                        {Object.keys(groupedByProduct).length === 0 && (
                            <p className="text-sm text-green-600">No stock data available.</p>
                        )}
                    </ul>
                </section>
            )}
        </div>
    );
};

export default ProductStockOverview;
