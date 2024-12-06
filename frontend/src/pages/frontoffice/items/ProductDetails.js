import React, {useState, useEffect} from 'react';
import {useParams} from 'react-router-dom';
import {getProductById, getProductReviews} from '../../../services/itemService';
import {addItem} from "../../../services/shoppingCart";
import axios from 'axios';

function ProductDetails() {
    const {id} = useParams();
    const [product, setProduct] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [showAllReviews, setShowAllReviews] = useState(false);
    const [reviews, setReviews] = useState([]);
    const [allReviewsLoaded, setAllReviewsLoaded] = useState(false);
    const userId = JSON.parse(localStorage.getItem("user_id"))

    useEffect(() => {
        const fetchProduct = async () => {
            try {
                setLoading(true);
                const fetchedProduct = await getProductById(id);
                setProduct(fetchedProduct);
                setReviews(fetchedProduct.reviews || []);
            } catch (err) {
                setError('Error fetching product details.');
                console.error(err);
            } finally {
                setLoading(false);
            }
        };

        fetchProduct();
    }, [id]);

    const handleApiError = async (response) => {
        throw new Error(response.message || "An unknown error occurred.");
    };

    const fetchAllReviews = async () => {
        const response = await getProductReviews(id);
        setReviews(response);
        setAllReviewsLoaded(true);
    };

    const handleAddToCart = async () => {
        try {
            product.quantity = 1;
            product.type = "product";
            const res = await addItem(userId, product);
            alert('Product successfully added to cart!');
        } catch (err) {
            if (!err.response.data.message) {
                alert('Failed to add product to cart. Please try again.');
            } else {
                alert(err.response.data.message);
            }
        }
    };

    const handleGetAllReviews = () => {
        if (!allReviewsLoaded) {
            fetchAllReviews();
        }
        setShowAllReviews(!showAllReviews);
    };

    if (loading) {
        return <p>Loading product details...</p>;
    }

    if (error) {
        return <p className="text-red-500">{error}</p>;
    }

    if (!product) {
        return null;
    }

    return (
        <div className="max-w-6xl mx-auto p-6 grid grid-cols-1 md:grid-cols-3 gap-6">
            {/* Left Column: General Information */}
            <div className="md:col-span-2">
                <div className="bg-white p-6 rounded-lg">
                    <h1 className="text-2xl font-bold mb-4">{product.name}</h1>
                    <p className="text-gray-500">{product.description}</p>
                    <p className="text-sm text-gray-700 mt-2">Brand: {product.brand}</p>
                    <p className="text-sm text-gray-700">Attribute: {product.attribute}</p>
                </div>

                <div className="bg-white p-6 rounded-lg">
                    <h2 className="text-lg font-semibold">Attributes</h2>
                    <div className="grid grid-cols-1 sm:grid-cols-2 mt-4">
                        <div>
                            <h3 className="font-medium mb-2">Physical Attributes</h3>
                            <ul>
                                {(product.physicalAttributes || []).map((attr, index) => (
                                    <li key={index} className="text-sm text-gray-700">
                                        {attr.type}: {attr.value}
                                    </li>
                                ))}
                            </ul>
                        </div>
                        <div>
                            <h3 className="font-medium mb-2">Technical Attributes</h3>
                            <ul>
                                {(product.technicalAttributes || []).map((attr, index) => (
                                    <li key={index} className="text-sm text-gray-700">
                                        {attr.type}: {attr.value}
                                    </li>
                                ))}
                            </ul>
                        </div>
                    </div>
                </div>
            </div>

            {/* Right Column: Pricing, Suppliers, and Buy Button */}
            <div>
                <div className="bg-white p-6 shadow-md rounded-lg top-6">
                    <h2 className="text-lg font-semibold">Price</h2>
                    <p className="mt-2"><strong>{product.purchasePrice.toFixed(2)}€</strong></p>
                    <p className="text-sm text-gray-700">IVA: {product.iva}%</p>
                </div>

                <div className="bg-white p-6 shadow-md rounded-lg mt-6">
                    <h2 className="text-lg font-semibold">Suppliers</h2>
                    <p className="text-sm text-gray-700">Primary Supplier: {product.primarySupplier}</p>
                    <p className="text-sm text-gray-700">
                        Suppliers List: {(product.suppliers || []).join(', ')}
                    </p>
                </div>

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
                    Average Rating: {product.averageRating.toFixed(1)}★ ({product.numReviews} reviews)
                </p>
                {(reviews || []).length === 0 ? (
                    <p className="text-sm text-gray-700 mt-2">No reviews yet.</p>
                ) : (
                    <div className="mt-4">
                        {reviews.map((review) => (
                            <div key={review.id} className="bg-white p-4 shadow-md rounded-lg mb-4">
                                <div className="flex items-center">
                                    <div
                                        className="w-8 h-8 bg-gray-300 rounded-full flex items-center justify-center text-white mr-4">
                                        <span className="text-sm text-gray-500">User</span>
                                    </div>
                                    <div>
                                        <p className="text-sm text-gray-700">
                                            <strong>Rating:</strong> {review.rating}★
                                        </p>
                                        <p className="text-sm text-gray-700 mt-2">{review.comment}</p>
                                    </div>
                                </div>
                            </div>
                        ))}
                    </div>
                )}
                <div className="mt-10 flex justify-center">
                    <button
                        onClick={handleGetAllReviews}
                        className="bg-gray-500 text-white py-1 px-4 rounded-lg hover:bg-gray-600 transition"
                    >
                        {showAllReviews ? 'Show Less' : 'Show More'}
                    </button>
                </div>
            </div>
        </div>
    );
}

export default ProductDetails;
