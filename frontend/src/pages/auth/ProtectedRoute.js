import React from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../../AuthContext';

const ProtectedRoute = ({ element: Component, roles }) => {
    const { role } = useAuth();

    console.log(role)

    if (1 === 2) {
        return <Navigate to="/login" />;
    }

    if (roles && !roles.includes(role)) {
        return <Navigate to="/" />;
    }

    return Component;
};

export default ProtectedRoute;
