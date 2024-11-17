import React from 'react';
import { useParams } from 'react-router-dom';
import products from './products.json';

function ProductDetails() {
  const { id } = useParams();
  const product = products.find((product) => product.id === id);

  if (!product) {
    return <p className="text-red-500">Product not found!</p>;
  }

  return (
    <div className="max-w-6xl mx-auto p-6 grid grid-cols-1 md:grid-cols-3 gap-6">
      {/* Left Column: General Information */}
      <div className="md:col-span-2">
        {/* Product Overview */}
        <div className="bg-white p-6 shadow-md rounded-lg">
          <h1 className="text-2xl font-bold mb-4">{product.name}</h1>
          <p className="text-gray-500">{product.description}</p>
          <p className="text-sm text-gray-700 mt-2">Brand: {product.brand}</p>
          <p className="text-sm text-gray-700">Attribute: {product.attribute}</p>
        </div>

        {/* Attributes */}
        <div className="bg-white p-6 shadow-md rounded-lg mt-6">
          <h2 className="text-lg font-semibold">Attributes</h2>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 mt-4">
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

        {/* Warehouse Stock */}
        <div className="bg-white p-6 shadow-md rounded-lg mt-6">
          <h2 className="text-lg font-semibold">Warehouse Stock</h2>
          <ul className="mt-2">
            {product.warehouseStocks.map((stock, index) => (
              <li key={index} className="text-sm text-gray-700">
                <strong>Warehouse:</strong> {stock.warehouseCode}<br />
                Total Stock: {stock.stock}<br />
                Live Stock: {stock.liveStock}<br />
                Minimum Stock: {stock.minStock}
              </li>
            ))}
          </ul>
        </div>
      </div>

      {/* Right Column: Pricing and Suppliers */}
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
      </div>

      {/* Reviews */}
      <div className="md:col-span-3 mt-6">
        <h2 className="text-lg font-semibold mb-4">Reviews</h2>
        <p className="text-sm text-yellow-500">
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
