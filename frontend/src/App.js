import React from 'react';
import { BrowserRouter as Router, Route, Routes, Link } from 'react-router-dom';
import Home from './home/Home';
import Products from './items/Products';
import Services from './items/Services';
import ProductDetails from './items/ProductDetails';
import Cart from './cart/Cart';

function App() {
  return (
    <Router>
      <div className="flex flex-col min-h-screen">
        {/* Navbar with dark background and white text */}
        <header className="bg-gray-800 shadow">
          <div className="container mx-auto px-6 py-4 flex justify-between items-center">
            <Link to="/" className="text-2xl font-bold text-white">
              Ecommerce
            </Link>
            <nav className="flex items-center space-x-6">
              <Link to="/" className="text-white hover:text-blue-400">Home</Link>
              <Link to="/products" className="text-white hover:text-blue-400">Products</Link>
              <Link to="/services" className="text-white hover:text-blue-400">Services</Link>
              <Link to="/cart" className="text-white hover:text-blue-400">Cart</Link>
            </nav>
          </div>
        </header>

        {/* Main content area with Routes */}
        <main className="flex-grow container mx-auto px-6 py-4">
          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/products" element={<Products />} />
            <Route path="/services" element={<Services />} />
            <Route path="/products/:id" element={<ProductDetails />} />
            <Route path="/cart" element={<Cart />} />
          </Routes>
        </main>

        {/* Footer */}
        <footer className="bg-gray-800 py-6 text-center text-gray-400">
          <p>© 2024 Ecommerce. All rights reserved.</p>
        </footer>
      </div>
    </Router>
  );
}

export default App;
