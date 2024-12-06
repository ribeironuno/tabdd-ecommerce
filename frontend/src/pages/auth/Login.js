import React, {useState} from "react";
import {useAuth} from "../../AuthContext";
import {useNavigate} from "react-router-dom";
import {login as loginRequest} from "../../services/authService";

const Login = () => {
    const {login} = useAuth();
    const [loading, setLoading] = useState(false);
    const navigate = useNavigate();
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState(null);
    const [isBackOffice, setIsBackOffice] = useState(false);

    const handleLogin = async () => {
        if (!email || !password) {
            setError("Please, provide an email and a password!");
            return;
        }

        try {
            setLoading(true);
            const data = await loginRequest(email, password, isBackOffice ? "backoffice" : "customer");
            setLoading(false);

            if (isBackOffice) {
                login(data.access_token, "backoffice");
                localStorage.setItem("user_id", JSON.stringify(data.user_id));
                navigate("/backoffice/warehouse");
            } else {
                login(data.access_token, "customer");
                localStorage.setItem("user_id", JSON.stringify(data.user_id));
                navigate("/products");
            }
        } catch (error) {
            setLoading(false);
            setError("Invalid login credentials! Please try again.");
            console.error("Login failed:", error);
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
                    <div className="flex items-center">
                        <input
                            type="checkbox"
                            id="backoffice"
                            checked={isBackOffice}
                            onChange={(e) => setIsBackOffice(e.target.checked)}
                            className="h-4 w-4 text-blue-600 border-gray-300 rounded focus:ring-blue-400"
                        />
                        <label htmlFor="backoffice" className="ml-2 text-sm text-gray-700">
                            I am a back-office user
                        </label>
                    </div>
                    {error && (
                        <p className="text-red-500 text-sm mb-4 text-center">{error}</p>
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

            {loading && (
                <div className="absolute inset-0 flex items-center justify-center bg-white bg-opacity-75">
                    <div className="flex flex-col items-center">
                        <div
                            className="animate-spin rounded-full h-16 w-16 border-t-4 border-blue-500 border-solid"></div>
                        <p className="text-gray-700 mt-4 text-lg">Loading...</p>
                    </div>
                </div>
            )}
        </div>
    );
};

export default Login;
