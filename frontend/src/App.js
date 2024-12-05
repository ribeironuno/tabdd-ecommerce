import React from "react";
import {
    BrowserRouter as Router,
    Routes,
    Route,
    Link,
    useLocation,
} from "react-router-dom";
import Home from "./pages/frontoffice/home/Home";
import Products from "./pages/frontoffice/items/Products";
import Services from "./pages/frontoffice/items/Services";
import ProductDetails from "./pages/frontoffice/items/ProductDetails";
import Cart from "./pages/frontoffice/cart/Cart";
import {AuthProvider, useAuth} from "./AuthContext";
import ProtectedRoute from "./pages/auth/ProtectedRoute";
import Login from "./pages/auth/Login";
import {FaInfoCircle} from "react-icons/fa";
import HomeWarehouse from "./pages/backoffice/warehouse/HomeWarehouse";
import HomeDeliveryOrder from "./pages/backoffice/HomeDeliveryOrder";
import HomeManager from "./pages/backoffice/manager/HomeManager";
import HomeCIO from "./pages/backoffice/cio/HomeCIO";
import ServiceDetails from "./pages/frontoffice/items/ServiceDetails";
import {registerUserAction} from "./services/analyticsService";
import Orders from "./pages/frontoffice/orders/Orders";
import Order from "./pages/frontoffice/orders/Order";
import BackOffice from "./pages/backoffice/BackOffice";
import {getCustomerOrders} from "./services/orderService";

const Navbar = () => {
    const {token, logout} = useAuth();

    const handleLogout = () => {
        logout();
    };

    return (
        <header className="bg-gray-800 shadow">
            <div className="container mx-auto py-4 flex justify-between items-center">
                <Link to="/" className="text-2xl font-bold text-white">
                    Ecommerce
                </Link>
                <nav className="flex items-center space-x-6">
                    <Link to="/products" className="text-white hover:text-blue-400">
                        Products
                    </Link>
                    <Link to="/services" className="text-white hover:text-blue-400">
                        Services
                    </Link>
                    <Link to="/cart" className="text-white hover:text-blue-400">
                        Cart
                    </Link>
                    {token ? (
                        <>
                            <Link to="/orders" className="text-white hover:text-blue-400">
                                Orders
                            </Link>
                            <button
                                onClick={handleLogout}
                                className="text-white hover:text-blue-400"
                            >
                                Logout
                            </button>
                        </>
                    ) : (
                        <Link to="/login" className="text-white hover:text-blue-400">
                            Login
                        </Link>
                    )}
                </nav>
            </div>
        </header>
    );
};

const BackOfficeNavbar = () => {
    const {logout} = useAuth();

    const handleLogout = () => {
        logout();
    };

    return (
        <header className="bg-gray-900 shadow">
            <div className="container mx-auto py-4 flex justify-between items-center">
                <Link to="/backoffice" className="text-2xl font-bold text-white">
                    BackOffice
                </Link>
                <nav className="flex items-center space-x-6">
                    <Link
                        to="/backoffice/warehouse"
                        className="text-white hover:text-blue-400"
                    >
                        Warehouse
                    </Link>
                    <Link
                        to="/backoffice/deliveryorder"
                        className="text-white hover:text-blue-400"
                    >
                        Delivery Order
                    </Link>
                    <Link
                        to="/backoffice/manager"
                        className="text-white hover:text-blue-400"
                    >
                        Manager
                    </Link>
                    <Link to="/backoffice/cio" className="text-white hover:text-blue-400">
                        CIO
                    </Link>
                    <button
                        onClick={handleLogout}
                        className="text-white hover:text-blue-400"
                    >
                        Logout
                    </button>
                </nav>
            </div>
        </header>
    );
};

const Footer = () => {
    const location = useLocation(); // Move useLocation to component level

    const handleInfoButtonClick = () => {
        const pageName = location.pathname;

        const payload = {
            page: pageName.startsWith("/") ? pageName.slice(1) : pageName,
            action: "HELP_BUTTON_CLICK",
        };
        registerUserAction(payload);
        alert("Ajuda!");
        console.log("Registered action", payload);
    };

    return (
        <footer className="bg-gray-800 py-6 text-center text-gray-400">
            <div className="container mx-auto flex justify-between items-center">
                <p>© 2024 Ecommerce. All rights reserved.</p>
                <button
                    className="flex items-center bg-blue-500 text-white px-4 py-2 rounded-md hover:bg-blue-600 transition"
                    onClick={handleInfoButtonClick}
                >
                    <FaInfoCircle className="w-5 h-5 mr-2"/>
                    Info about this page
                </button>
            </div>
        </footer>
    );
};

// Main Content Component
const AppContent = () => {
    const location = useLocation();
    const {loading} = useAuth();

    const isBackOffice = location.pathname.startsWith("/backoffice");
    const hideNavbarAndFooterRoutes = ["/login"];

    if (loading) {
        return <div>Loading...</div>;
    }

    return (
        <div className="flex flex-col min-h-screen">
            {!hideNavbarAndFooterRoutes.includes(location.pathname) &&
                (isBackOffice ? <BackOfficeNavbar/> : <Navbar/>)}

            <main className="flex-grow container mx-auto">
                <Routes>
                    <Route path="/" element={<Home/>}/>
                    <Route path="/products" element={<Products/>}/>
                    <Route path="/services" element={<Services/>}/>
                    <Route
                        path="/orders"
                        element={
                            <Orders
                                getOrders={async (token, page) =>
                                    getCustomerOrders(token, page)
                                }
                                title={"My Orders"}
                                navigatePath={"/orders/"}
                            />
                        }
                    />
                    <Route path="/products/:id" element={<ProductDetails/>}/>
                    <Route path="/services/:id" element={<ServiceDetails/>}/>
                    <Route path="/orders/:id" element={<Order/>}/>
                    <Route path="/cart" element={<Cart/>}/>
                    <Route path="/login" element={<Login/>}/>
                    <Route
                        path="/backoffice/*"
                        element={
                            <ProtectedRoute
                                roles={["backoffice"]}
                                element={
                                    <Routes>
                                        <Route path="" element={<BackOffice />} />
                                        <Route path="warehouse" element={<HomeWarehouse/>}/>
                                        <Route
                                            path="deliveryorder"
                                            element={<HomeDeliveryOrder/>}
                                        />
                                        <Route path="deliveryorder/:id" element={<Order/>}/>
                                        <Route path="manager" element={<HomeManager/>}/>
                                        <Route path="cio" element={<HomeCIO/>}/>
                                    </Routes>
                                }
                            />
                        }
                    />
                </Routes>
            </main>

            {!hideNavbarAndFooterRoutes.includes(location.pathname) && <Footer/>}
        </div>
    );
};

function App() {
    return (
        <Router>
            <AuthProvider>
                <AppContent/>
            </AuthProvider>
        </Router>
    );
}

export default App;
