import React from 'react';
import { FaShippingFast, FaCheckCircle, FaRegSmileBeam } from 'react-icons/fa';

function Home() {
  return (
    <div className="bg-gray-100 flex flex-col items-center text-center p-8">
      {/* Hero Section */}
      <section className="bg-gray-800 text-white w-full py-20 rounded-lg shadow-lg mb-10">
        <h1 className="text-4xl md:text-5xl font-bold mb-4">Welcome to Ecommerce!</h1>
        <p className="text-lg md:text-xl mb-6">Discover quality products, services and exclusive deals just for you!</p>
        <a
          href="/products"
          className="bg-white text-gray-800 font-semibold py-2 px-6 rounded-full shadow hover:bg-gray-200 transition duration-300"
        >
          Start Shopping
        </a>
      </section>

      {/* Benefits Section */}
      <section className="container mx-auto py-6 text-gray-700">
        <h2 className="text-3xl font-bold mb-6">Why Shop With Us?</h2>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-8">
          {/* Benefit 1: Fast Shipping */}
          <div className="flex flex-col items-center text-center p-6 bg-white rounded-lg shadow-lg hover:shadow-xl transition-shadow duration-300">
            <FaShippingFast className="text-blue-600 text-5xl mb-4" />
            <h3 className="text-xl font-semibold mb-2">Fast Shipping</h3>
            <p className="text-lg">Get your products delivered quickly and reliably to your door.</p>
          </div>

          {/* Benefit 2: Revised Products */}
          <div className="flex flex-col items-center text-center p-6 bg-white rounded-lg shadow-lg hover:shadow-xl transition-shadow duration-300">
            <FaCheckCircle className="text-green-600 text-5xl mb-4" />
            <h3 className="text-xl font-semibold mb-2">Revised Products</h3>
            <p className="text-lg">Every product is carefully revised and checked for quality.</p>
          </div>

          {/* Benefit 3: Customer Satisfaction */}
          <div className="flex flex-col items-center text-center p-6 bg-white rounded-lg shadow-lg hover:shadow-xl transition-shadow duration-300">
            <FaRegSmileBeam className="text-yellow-500 text-5xl mb-4" />
            <h3 className="text-xl font-semibold mb-2">Customer Satisfaction</h3>
            <p className="text-lg">We aim for 100% customer satisfaction with every purchase.</p>
          </div>
        </div>
      </section>
    </div>
  );
}

export default Home;
