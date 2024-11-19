import React, {useState} from 'react';
import {useAuth} from '../../AuthContext';
import {useNavigate} from 'react-router-dom';
import {login as loginRequest} from "../../services/authService";


const Login = () => {
    const {login} = useAuth();
    const navigate = useNavigate();
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState(null);

    const handleLogin = async () => {
        if (!email || !password) {
            setError("Please, provide an email and a password!");
            return;
        }

        try {
            // TODO: uncomment
            // const userData = await loginRequest(email, password);

            // TODO: remove
            const userData = {
                role: "backoffice"
            }

            login(userData);

            setEmail('');
            setPassword('');

            if (userData.role === 'backoffice') {
                navigate('/backoffice/warehouse');
            } else if (userData.role === 'customer') {
                navigate('/products');
            } else {
                navigate('/');
            }

        } catch (error) {
            setError('Invalid login credentials! Please try again.');
            console.error('Login failed:', error);
        }
    };

    return (
        <div className="min-h-screen flex items-center justify-center">
            <div className="w-full max-w-md p-6 bg-white shadow-md rounded-md">
                <h1 className="text-2xl font-semibold text-gray-700 text-center">
                    Login
                </h1>
                <p className="text-gray-500 text-sm text-center mb-6">
                    Welcome back! Please log in to your account.
                </p>
                <form className="space-y-4">
                    <div>
                        <label
                            htmlFor="email"
                            className="block text-sm font-medium text-gray-700"
                        >
                            Email
                        </label>
                        <input
                            type="text"
                            id="email"
                            placeholder="Enter your email"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            className="mt-1 block w-full px-4 py-2 bg-gray-50 border rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-400"
                        />
                    </div>
                    <div>
                        <label
                            htmlFor="password"
                            className="block text-sm font-medium text-gray-700"
                        >
                            Password
                        </label>
                        <input
                            type="password"
                            id="password"
                            placeholder="Enter your password"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            className="mt-1 block w-full px-4 py-2 bg-gray-50 border rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-400"
                        />
                    </div>
                    {error && (
                        <p className="text-red-500 text-sm mb-4 text-center">
                            {error}
                        </p>
                    )}
                    <button
                        type="button"
                        onClick={handleLogin}
                        className="w-full bg-blue-500 text-white py-2 rounded-md hover:bg-blue-600 transition"
                    >
                        Login
                    </button>
                </form>
            </div>
        </div>
    );
};

export default Login;
