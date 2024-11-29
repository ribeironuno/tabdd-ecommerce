import React from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../../AuthContext';

const ProtectedRoute = ({ element: Component, roles }) => {
    const { role } = useAuth();

    if (!role) {
        return <Navigate to="/login" />;
    }

    if (roles && !roles.includes(role)) {
        return <Navigate to="/" />;
    }

    return Component;
};

export default ProtectedRoute;
