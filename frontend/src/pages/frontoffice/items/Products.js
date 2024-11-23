import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import {getAllProducts, getAllProductsByCategory} from '../../../services/itemService';

function Products() {
    const [products, setProducts] = useState([]);
    const [filteredProducts, setFilteredProducts] = useState([]);
    const [searchTerm, setSearchTerm] = useState('');
    const [error, setError] = useState(null);

    useEffect(() => {
        const fetchProducts = async () => {
            try {
                const fetchedProducts = await getAllProducts();
                fetchedProducts.map((product) => {product.type = "product"})
                setProducts(fetchedProducts);
                setFilteredProducts(fetchedProducts);
            } catch (err) {
                console.error('Failed to fetch products:', err);
                setError('Unable to load products at the moment.');
            }
        };

        fetchProducts();
    }, []);

    const handleSearch = async () => {
        if (!searchTerm.trim()) {
            setFilteredProducts(products)
            return;
        }

        try {
            const response = await getAllProductsByCategory(searchTerm);
            setFilteredProducts(response);
        } catch (err) {
            console.error('Failed to fetch products by category:', err);
            setError('Unable to load products for the specified category.');
        }
    };

    const handleSearchInputChange = (event) => {
        setSearchTerm(event.target.value);
    };

    if (error) {
        return <div>Error: {error}</div>;
    }

    if (products.length === 0) {
        return <div>Loading products...</div>;
    }

    return (
        <div>
            <h2 className="text-xl font-semibold text-gray-700 mt-6">Our Products</h2>
            <p className="text-gray-600">Browse our range of amazing products available for purchase.</p>

            {/* Search Bar on the Right */}
            <div className="flex justify-end items-center my-4">
                <input
                    type="text"
                    value={searchTerm}
                    onChange={handleSearchInputChange}
                    placeholder="Type a category"
                    className="border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500 px-4 py-2 mr-2"
                />
                <button
                    onClick={handleSearch}
                    className="bg-blue-500 text-white px-4 py-2 rounded-md hover:bg-blue-600 transition-colors"
                >
                    Search
                </button>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-4 mt-4">
                {filteredProducts.map((product) => (
                    <Link to={`/products/${product.id}`} key={product.id} className="block">
                        <div className="border p-4 rounded-lg shadow-sm hover:shadow-md transition-shadow">
                            <h3 className="text-lg font-bold">{product.name}</h3>
                            <p className="text-gray-500">{product.description}</p>
                            <p className="text-sm text-gray-700">Brand: {product.brand}</p>
                            <p className="text-sm text-gray-700">Price: {product.purchasePrice.toFixed(2)}€</p>
                            <p className="text-sm text-yellow-500">Rating: {product.averageRating}★</p>
                        </div>
                    </Link>
                ))}
            </div>

            {/* Show message if no products match the search */}
            {filteredProducts.length === 0 && (
                <div className="text-gray-500 mt-4">No products found for the selected category.</div>
            )}
        </div>
    );
}

export default Products;