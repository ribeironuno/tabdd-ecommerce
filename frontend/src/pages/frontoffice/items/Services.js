import React, {useState, useEffect} from 'react';
import {Link} from 'react-router-dom';
import {getAllServices} from '../../../services/itemService';

function Services() {
    const [services, setServices] = useState([]);
    const [error, setError] = useState(null);

    useEffect(() => {
        const fetchServices = async () => {
            try {
                const fetchedServices = await getAllServices();
                setServices(fetchedServices);
            } catch (err) {
                console.error('Failed to fetch services:', err);
                setError('Unable to load services at the moment.');
            }
        };

        fetchServices();
    }, []);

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

            <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-4 mt-4">
                {services.map((service) => (
                    <Link to={`/services/${service.id}`} key={service.id} className="block">
                        <div className="border p-4 rounded-lg shadow-sm hover:shadow-md transition-shadow">
                            <h3 className="text-lg font-bold">{service.name}</h3>
                            <p className="text-gray-500">{service.description}</p>
                            <p className="text-sm text-gray-700">Brand: {service.brand}</p>
                            <p className="text-sm text-gray-700">Price: {service.purchasePrice.toFixed(2)}€</p>
                            <p className="text-sm text-yellow-500">Rating: {service.averageRating}★</p>
                        </div>
                    </Link>
                ))}
            </div>
        </div>
    );
}

export default Services;
