import React from 'react';
import {useParams} from 'react-router-dom';
import products from '../../../assets/products.json';

function ProductDetails() {
    const {id} = useParams();
    const product = products.find((product) => product.id === id);

    if (!product) {
        return <p className="text-red-500">Product not found!</p>;
    }

    const handleAddToCart = () => {
        console.log(`Buying ${product.name}`);
    };

    return (
        <div className="max-w-6xl mx-auto p-6 grid grid-cols-1 md:grid-cols-3 gap-6">
            {/* Left Column: General Information */}
            <div className="md:col-span-2">
                {/* Product Overview */}
                <div className="bg-white p-6 rounded-lg">
                    <h1 className="text-2xl font-bold mb-4">{product.name}</h1>
                    <p className="text-gray-500">{product.description}</p>
                    <p className="text-sm text-gray-700 mt-2">Brand: {product.brand}</p>
                    <p className="text-sm text-gray-700">Attribute: {product.attribute}</p>
                </div>

                {/* Attributes */}
                <div className="bg-white p-6 rounded-lg">
                    <h2 className="text-lg font-semibold">Attributes</h2>
                    <div className="grid grid-cols-1 sm:grid-cols-2 mt-4">
                        <div>
                            <h3 className="font-medium mb-2">Physical Attributes</h3>
                            <ul>
                                {product.physicalAttributes.map((attr, index) => (
                                    <li key={index} className="text-sm text-gray-700">
                                        {attr.type}: {attr.value}
                                    </li>
                                ))}
                            </ul>
                        </div>
                        <div>
                            <h3 className="font-medium mb-2">Technical Attributes</h3>
                            <ul>
                                {product.technicalAttributes.map((attr, index) => (
                                    <li key={index} className="text-sm text-gray-700">
                                        {attr.type}: {attr.value}
                                    </li>
                                ))}
                            </ul>
                        </div>
                    </div>
                </div>

                {/* Warehouses Stock */}
                <div className="bg-white p-6 shadow-md rounded-lg">
                    <h2 className="text-lg font-semibold">Warehouses Stock</h2>
                    <ul className="mt-2">
                        {product.warehouseStocks.map((stock, index) => (
                            <li key={index} className="text-sm text-gray-700">
                                <strong>Warehouse:</strong> {stock.warehouseCode}<br/>
                                Live Stock: {stock.liveStock}<br/>
                            </li>
                        ))}
                    </ul>
                </div>
            </div>

            {/* Right Column: Pricing, Suppliers, and Buy Button */}
            <div>
                {/* Price Card */}
                <div className="bg-white p-6 shadow-md rounded-lg top-6">
                    <h2 className="text-lg font-semibold">Price</h2>
                    <p className="mt-2"><strong>{product.purchasePrice.toFixed(2)}€</strong></p>
                    <p className="text-sm text-gray-700">IVA: {product.iva}%</p>
                </div>

                {/* Suppliers Card */}
                <div className="bg-white p-6 shadow-md rounded-lg mt-6">
                    <h2 className="text-lg font-semibold">Suppliers</h2>
                    <p className="text-sm text-gray-700">Primary Supplier: {product.primarySupplier}</p>
                    <p className="text-sm text-gray-700">Suppliers List: {product.suppliersList.join(', ')}</p>
                </div>

                {/* Buy Button */}
                <div className="bg-white p-6 rounded-lg mt-6 flex justify-center">
                    <button
                        onClick={handleAddToCart}
                        className="bg-blue-500 text-white py-2 px-6 rounded-lg hover:bg-blue-600 transition"
                    >
                        Add to Cart
                    </button>
                </div>
            </div>

            {/* Reviews */}
            <div className="md:col-span-3">
                <h2 className="text-2xl font-bold mb-4 ml-6">Reviews</h2>
                <p className="text-sm font-bold text-yellow-500 ml-6">
                    Average Rating: {product.averageRating}★ ({product.numReviews} reviews)
                </p>
                {product.reviews.length === 0 ? (
                    <p className="text-sm text-gray-700 mt-2">No reviews yet.</p>
                ) : (
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 mt-4">
                        {product.reviews.map((review) => (
                            <div key={review.id} className="bg-white p-4 shadow-md rounded-lg">
                                <p className="text-sm text-gray-700">
                                    <strong>Rating:</strong> {review.rating}★
                                </p>
                                <p className="text-sm text-gray-700 mt-2">{review.comment}</p>
                            </div>
                        ))}
                    </div>
                )}
            </div>
        </div>
    );
}

export default ProductDetails;
