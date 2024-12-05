import React, {useState, useEffect} from 'react';
import {getProductsMinStock} from "../../../services/itemService";
import PageVisitTracker from "../../common/PageVisitTracker";

const ProductsBellowMinStock = () => {
    const [lowStockProducts, setLowStockProducts] = useState([]);
    const [selectedProductId, setSelectedProductId] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        const fetchLowStockProducts = async () => {
            try {
                setLoading(true);
                const products = await getProductsMinStock();
                setLowStockProducts(products);
            } catch (err) {
                setError('Error fetching low-stock products.');
                console.error(err);
            } finally {
                setLoading(false);
            }
        };

        fetchLowStockProducts();
    }, []);

    const handleProductClick = (productId) => {
        setSelectedProductId((prevId) => (prevId === productId ? null : productId));
    };

    return (
        <div className="p-6">
            <PageVisitTracker/>

            {/* Header */}
            <header className="flex flex-col items-start bg-white shadow-md p-4 rounded-md">
                <h1 className="text-2xl font-bold text-gray-700">
                    Products Below Minimum Stock </h1>
            </header>

            {loading && <p>Loading products...</p>}
            {error && <p className="text-red-500">{error}</p>}
            {!loading && !error && (
                <section className="my-6 bg-white p-4 rounded-md shadow-md">
                    <ul className="mt-4 space-y-3">
                        {lowStockProducts.map((product) => (
                            <li
                                key={product.productId}
                                className="bg-gray-100 p-4 rounded-lg shadow-md hover:bg-gray-200 transition cursor-pointer"
                            >
                                <div
                                    className="flex justify-between items-center"
                                    onClick={() => handleProductClick(product.productId)}
                                >
                                    <p className="text-sm font-medium text-gray-800">{product.productName}</p>
                                    <p className="text-sm text-blue-500 font-semibold">
                                        {selectedProductId === product.productId ? 'Hide Details' : 'View Details'}
                                    </p>
                                </div>
                                {/* Product Details */}
                                {selectedProductId === product.productId && (
                                    <div className="mt-4 bg-gray-50 p-4 rounded-lg border border-gray-200">
                                        <h5 className="text-sm font-semibold text-gray-700">Suppliers:</h5>
                                        <ul className="mt-2 space-y-1">
                                            {product.suppliers.map((supplier, index) => (
                                                <li key={index} className="text-sm text-gray-700">
                                                    - {supplier}
                                                </li>
                                            ))}
                                        </ul>
                                        <h5 className="text-sm font-semibold mt-4 text-gray-700">Warehouse Limits:</h5>
                                        <ul className="mt-2 space-y-3">
                                            {product.warehouseLimits.map((warehouse, index) => (
                                                <li
                                                    key={index}
                                                    className="bg-white p-3 rounded-lg border border-gray-200 shadow-sm"
                                                >
                                                    <p className="text-sm text-gray-800">
                                                        <strong>Warehouse Code:</strong> {warehouse.warehouseCode}
                                                    </p>
                                                    <p className="text-sm text-gray-600">
                                                        <strong>Live Stock:</strong> {warehouse.liveStock}
                                                    </p>
                                                    <p className="text-sm text-gray-600">
                                                        <strong>Stock:</strong> {warehouse.stock}
                                                    </p>
                                                    <p className="text-sm text-red-500">
                                                        <strong>Minimum Stock:</strong> {warehouse.minStock}
                                                    </p>
                                                </li>
                                            ))}
                                        </ul>
                                    </div>
                                )}
                            </li>
                        ))}
                        {lowStockProducts.length === 0 && (
                            <p className="text-sm text-green-600">All products are sufficiently stocked.</p>
                        )}
                    </ul>
                </section>
            )}
        </div>
    );
};

export default ProductsBellowMinStock;