import React, { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import { getPaginatedProducts, getAllProductsByCategory } from "../../../services/itemService";

function Products() {
    const [products, setProducts] = useState([]);
    const [filteredProducts, setFilteredProducts] = useState([]);
    const [searchTerm, setSearchTerm] = useState("");
    const [error, setError] = useState(null);
    const [currentPage, setCurrentPage] = useState(0);
    const [searchCurrentPage, setSearchCurrentPage] = useState(0);
    const [pageSize] = useState(9);
    const [isSearching, setIsSearching] = useState(false);

    useEffect(() => {
        if (!isSearching) {
            const fetchProducts = async () => {
                try {
                    const response = await getPaginatedProducts(currentPage, pageSize);
                    setProducts(response);
                    setFilteredProducts(response);
                } catch (err) {
                    console.error("Failed to fetch products:", err);
                    setError("Unable to load products at the moment.");
                }
            };

            fetchProducts();
        }
    }, [currentPage, isSearching]);

    useEffect(() => {
        if (isSearching && searchTerm.trim()) {
            const fetchFilteredProducts = async () => {
                try {
                    const response = await getAllProductsByCategory(searchTerm, searchCurrentPage, pageSize);
                    setFilteredProducts(response);
                } catch (err) {
                    console.error("Failed to fetch products by category:", err);
                    setError("Unable to load products for the specified category.");
                }
            };

            fetchFilteredProducts();
        } else if (!searchTerm.trim()) {
            setIsSearching(false);
            setFilteredProducts(products);
        }
    }, [searchCurrentPage, isSearching, searchTerm, products]);

    const handleSearch = () => {
        if (!searchTerm.trim()) {
            setIsSearching(false);
            setSearchCurrentPage(0);
            setFilteredProducts(products);
            return;
        }

        setIsSearching(true);
        setSearchCurrentPage(0);
    };

    const handleSearchInputChange = (event) => {
        setSearchTerm(event.target.value);
    };

    const handlePreviousPage = () => {
        if (isSearching) {
            if (searchCurrentPage > 0) {
                setSearchCurrentPage(searchCurrentPage - 1);
            }
        } else {
            if (currentPage > 0) {
                setCurrentPage(currentPage - 1);
            }
        }
    };

    const handleNextPage = () => {
        if (isSearching) {
            if (filteredProducts.length === pageSize) {
                setSearchCurrentPage(searchCurrentPage + 1);
            }
        } else {
            if (products.length === pageSize) {
                setCurrentPage(currentPage + 1);
            }
        }
    };

    if (error) {
        return <div>Error: {error}</div>;
    }

    if (products.length === 0 && !isSearching) {
        return <div>Loading products...</div>;
    }

    return (
        <div>
            <h2 className="text-xl font-semibold text-gray-700 mt-6">Our Products</h2>
            <p className="text-gray-600">Browse our range of amazing products available for purchase.</p>

            {/* Search Bar */}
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

            {/* Products Grid */}
            <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-4 mt-4">
                {filteredProducts.map((product) => (
                    <Link to={`/products/${product.id}`} key={product.id} className="block">
                        <div className="border p-4 rounded-lg shadow-sm hover:shadow-md transition-shadow h-48 flex flex-col">
                            <h3 className="text-lg font-bold truncate">{product.name}</h3>
                            <p className="text-gray-500 line-clamp-3 overflow-hidden">{product.description}</p>
                            <div className="mt-auto">
                                <p className="text-sm text-gray-700">Brand: {product.brand}</p>
                                <p className="text-sm text-gray-700">Price: {product.purchasePrice.toFixed(2)}€</p>
                                <p className="text-sm text-yellow-500">Rating: {product.averageRating.toFixed(1)}★</p>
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
                        isSearching ? searchCurrentPage === 0 : currentPage === 0 ? "opacity-50 cursor-not-allowed" : ""
                    }`}
                    disabled={isSearching ? searchCurrentPage === 0 : currentPage === 0}
                >
                    Previous
                </button>
                <span className="text-gray-700">
                    Page{" "}
                    <span className="font-semibold">
                        {isSearching ? searchCurrentPage + 1 : currentPage + 1}
                    </span>
                </span>
                <button
                    onClick={handleNextPage}
                    className={`px-4 py-2 bg-gray-200 rounded hover:bg-gray-300 ${
                        isSearching ? filteredProducts.length < pageSize : products.length < pageSize
                            ? "opacity-50 cursor-not-allowed"
                            : ""
                    }`}
                    disabled={isSearching ? filteredProducts.length < pageSize : products.length < pageSize}
                >
                    Next
                </button>
            </div>

            {/* No Products Found */}
            {filteredProducts.length === 0 && (
                <div className="text-gray-500 mt-4">No products found for the selected category.</div>
            )}
        </div>
    );
}

export default Products;