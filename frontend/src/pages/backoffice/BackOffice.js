import React from 'react';

const BackOffice = () => {
    return (
        <div className="p-6 min-h-full flex flex-col items-center">
            <h1 className="text-3xl font-bold text-gray-800 mb-6 mt-20">Welcome to BackOffice</h1>

            {/* Image Section */}
            <img
                src="https://indianmemetemplates.com/wp-content/uploads/chill-guy.png" // Replace with the actual image URL
                alt="Three chill guys"
                className="w-80 h-80 rounded-full shadow-md mb-4 mt-20"
            />
        </div>
    );
};

export default BackOffice;
