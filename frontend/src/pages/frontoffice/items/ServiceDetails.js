import React, {useState, useEffect} from 'react';
import {useParams} from 'react-router-dom';
import {getServiceById} from '../../../services/itemService';
import {FaRegClock} from "react-icons/fa";
import {addItem} from "../../../services/shoppingCart";

function ServiceDetails() {
    const {id} = useParams();
    const [service, setService] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const userId = "c9654d76-d70a-49cd-be80-eb041c6b961a";

    useEffect(() => {
        const fetchService = async () => {
            try {
                setLoading(true);
                const fetchedService = await getServiceById(id);
                setService(fetchedService);
            } catch (err) {
                setError('Error fetching fetch details.');
                console.error(err);
            } finally {
                setLoading(false);
            }
        };

        fetchService();
    }, [id]);

    if (loading) {
        return <p>Loading service details...</p>;
    }

    if (error) {
        return <p className="text-red-500">{error}</p>;
    }

    if (!service) {
        return null;
    }

    const handleAddToCart = async () => {
        try {
            service.quantity = 1;
            service.type = "service"
            const res = await addItem(userId, service);
            console.log(res)
            alert('Service successfully added to cart!');
        } catch (err) {
            if (!err.response.data.message) {
                alert('Failed to add service to cart. Please try again.');
            } else {
                alert(err.response.data.message);
            }
        }
    };

    return (
        <div className="max-w-6xl mx-auto p-6 grid grid-cols-1 md:grid-cols-3 gap-6">
            {/* Left Column: General Information */}
            <div className="md:col-span-2">
                <div className="bg-white p-6 rounded-lg">
                    <h1 className="text-2xl font-bold mb-4">{service.name}</h1>
                    <p className="text-gray-500">{service.description}</p>
                    <p className="text-sm text-gray-700 mt-2">Brand: {service.brand}</p>
                </div>
                <div className="bg-white p-6 rounded-lg">
                    <h2 className="text-lg font-semibold">Duration</h2>
                    <div className="mt-4 flex items-center">
                        <FaRegClock className="text-blue-600 text-5xl mr-4"/>
                        <span>{service.duration} hours.</span>
                    </div>
                </div>

            </div>

            {/* Right Column: Pricing, Suppliers, and Buy Button */}
            <div>
                <div className="bg-white p-6 shadow-md rounded-lg top-6">
                    <h2 className="text-lg font-semibold">Price</h2>
                    <p className="mt-2"><strong>{service.purchasePrice.toFixed(2)}€</strong></p>
                    <p className="text-sm text-gray-700">IVA: {service.iva}%</p>
                </div>

                <div className="bg-white p-6 shadow-md rounded-lg mt-6">
                    <h2 className="text-lg font-semibold">Suppliers</h2>
                    <p className="text-sm text-gray-700">Primary Supplier: {service.primarySupplier}</p>
                    <p className="text-sm text-gray-700">
                        Suppliers List: {(service.suppliersList || []).join(', ')}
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
                    Average Rating: {service.averageRating}★ ({service.numReviews} reviews)
                </p>
                {(service.reviews || []).length === 0 ? (
                    <p className="text-sm text-gray-700 mt-2">No reviews yet.</p>
                ) : (
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 mt-4">
                        {service.reviews.map((review) => (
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

export default ServiceDetails;
