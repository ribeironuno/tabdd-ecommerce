import React from 'react';
import ProductsBellowMinStock from "./ProductsBelowMinStock";

const HomeWarehouse = () => {
    return (
        <div className="max-w-6xl mx-auto p-6">
            <h2 className="text-2xl font-bold mb-4 text-gray-700">Warehouse Dashboard</h2>

            <ProductsBellowMinStock/>

        </div>
    );
};

export default HomeWarehouse;