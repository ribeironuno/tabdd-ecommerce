import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { getPaginatedServices } from '../../../services/itemService';

function Services() {
    const [services, setServices] = useState([]);
    const [error, setError] = useState(null);
    const [currentPage, setCurrentPage] = useState(0);
    const [pageSize] = useState(9);

    useEffect(() => {
        const fetchServices = async () => {
            try {
                const fetchedServices = await getPaginatedServices(currentPage, pageSize);
                console.log(fetchedServices)
                setServices(fetchedServices);
            } catch (err) {
                console.error('Failed to fetch services:', err);
                setError('Unable to load services at the moment.');
            }
        };

        fetchServices();
    }, [currentPage]);

    const handlePreviousPage = () => {
        if (currentPage > 0) {
            setCurrentPage(currentPage - 1);
        }
    };

    const handleNextPage = () => {
        if (services.length === pageSize) {
            setCurrentPage(currentPage + 1);
        }
    };

    if (error) {
        return <div>Error: {error}</div>;
    }

    if (services.length === 0) {
        return <div>Loading services...</div>;
    }

    return (
        <div>
            <h2 className="text-xl font-semibold text-gray-700 mt-6">Our Services</h2>
            <p className="text-gray-600">Browse our range of amazing services available for purchase.</p>

            {/* Services Grid */}
            <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-4 mt-4">
                {services.map((service) => (
                    <Link to={`/services/${service.id}`} key={service.id} className="block">
                        <div
                            className="border p-4 rounded-lg shadow-sm hover:shadow-md transition-shadow h-48 flex flex-col"
                        >
                            <h3 className="text-lg font-bold truncate">{service.name}</h3>
                            <p className="text-gray-500 overflow-hidden text-ellipsis line-clamp-3">{service.description}</p>
                            <div className="mt-auto">
                                <p className="text-sm text-gray-700">Brand: {service.brand}</p>
                                <p className="text-sm text-gray-700">Price: {service.purchasePrice.toFixed(2)}€</p>
                                <p className="text-sm text-yellow-500">Rating: {service.averageRating.toFixed(1)}★</p>
                            </div>
                        </div>
                    </Link>
                ))}
            </div>

            {/* Pagination Controls */}
            <div className="flex justify-center items-center mt-4 mb-4 gap-10">
                <button
                    onClick={handlePreviousPage}
                    className={`px-4 py-2 bg-gray-200 rounded hover:bg-gray-300 ${
                        currentPage === 0 ? 'opacity-50 cursor-not-allowed' : ''
                    }`}
                    disabled={currentPage === 0}
                >
                    Previous
                </button>
                <span className="text-gray-700">
                    Page <span className="font-semibold">{currentPage + 1}</span>
                </span>
                <button
                    onClick={handleNextPage}
                    className={`px-4 py-2 bg-gray-200 rounded hover:bg-gray-300 ${
                        services.length < pageSize ? 'opacity-50 cursor-not-allowed' : ''
                    }`}
                    disabled={services.length < pageSize}
                >
                    Next
                </button>
            </div>

            {/* No Services Found */}
            {services.length === 0 && (
                <div className="text-gray-500 mt-4">No services found for the selected page.</div>
            )}
        </div>
    );
}

export default Services;
