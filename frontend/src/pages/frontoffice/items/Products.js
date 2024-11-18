import React from 'react';
import { Link } from 'react-router-dom';
import products from '../../../assets/products.json';

function Products() {
  return (
    <div>
      <h2 className="text-xl font-semibold text-gray-700 mt-6">Our Products</h2>
      <p className="text-gray-600">Browse our range of amazing products available for purchase.</p>
      
      <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-4 mt-4">
        {products.map((product) => (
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
    </div>
  );
}

export default Products;
