import React, {useEffect, useState} from "react";
import config from "../../../config";
import {hasSelectionSupport} from "@testing-library/user-event/dist/utils";

const PRODUCT_URL = config.PRODUCTS_URL;
//const userId = "2e5a88da-9051-4ea0-91a8-d642b367ce9e";
const userId = JSON.parse(localStorage.getItem("user_id"))

function Cart() {
    const [cartData, setCartData] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [voucher, setVoucher] = useState(undefined);
    const [address, setAddress] = useState({
        country: "",
        city: "",
        street: "",
        postalCode: "",
    });
    const [processing, setProcessing] = useState(false);
    const [checkoutInfo, setCheckoutInfo] = useState(null);
    const [remainingTime, setRemainingTime] = useState(0);

    // Timer for processing state
    useEffect(() => {
        let timer;
        if (processing && remainingTime > 0) {
            timer = setInterval(() => {
                setRemainingTime((prevTime) => (prevTime > 0 ? prevTime - 1 : 0));
            }, 1000);
        }
        return () => clearInterval(timer);
    }, [processing, remainingTime]);

    // Common function to handle API errors
    const handleApiError = async (response) => {
        const errorData = await response.json();
        throw new Error(errorData.message || "An unknown error occurred.");
    };

    useEffect(() => {
        let intervalId;

        async function fetchCart() {
            const url = `${PRODUCT_URL}/shoppingCarts/${userId}`;
            const options = {
                method: "GET",
                headers: {"Content-Type": "application/json"},
            };

            try {
                const response = await fetch(url, options);
                if (!response.ok) {
                    await handleApiError(response);
                }
                const json = await response.json();
                if (json.checkout) {
                    setCheckoutInfo(json.checkout);
                    setRemainingTime((json.checkout.expiresAt - Date.now()) / 1000);
                }
                setCartData(json);
                setAddress(json.deliveryAddress || {});
            } catch (error) {
                setError(error.message);
            } finally {
                setLoading(false);
            }
        }

        fetchCart();

        intervalId = setInterval(fetchCart, 5000); // 5000ms = 5 seconds

        return () => {
            if (intervalId) {
                clearInterval(intervalId);
            }
        };
    }, []);

    // Handle address changes
    const handleAddressChange = (field, value) => {
        setAddress((prev) => ({...prev, [field]: value}));
    };

    // Handle item removal
    const handleRemoveItem = async (itemId) => {
        try {
            const url = `${PRODUCT_URL}/shoppingCarts/removeItem?customerId=${userId}&itemId=${itemId}`;
            const response = await fetch(url, {
                method: "POST",
                headers: {"Content-Type": "application/json"},
            });

            if (!response.ok) {
                await handleApiError(response);
            }

            const updatedCart = await response.json();
            setCartData(updatedCart);
        } catch (error) {
            alert(error.message);
        }
    };

    // Handle voucher removal
    const handleRemoveVoucher = async () => {
        try {
            const url = `${PRODUCT_URL}/shoppingCarts/deleteVoucher?customerId=${userId}`;
            const response = await fetch(url, {
                method: "POST",
                headers: {"Content-Type": "application/json"},
            });

            if (!response.ok) {
                await handleApiError(response);
            }

            const updatedCart = await response.json();
            setCartData(updatedCart);
        } catch (error) {
            alert(error.message);
        }
    };

    // Handle voucher addition
    const handleAddVoucher = async (code) => {
        if (!code) {
            alert("Please enter a voucher code.");
            return;
        }
        try {
            const url = `${PRODUCT_URL}/shoppingCarts/addVoucher?customerId=${userId}&voucherId=${code}`;
            const response = await fetch(url, {
                method: "POST",
                headers: {"Content-Type": "application/json"},
            });

            if (!response.ok) {
                await handleApiError(response);
            }

            const updatedCart = await response.json();
            setCartData(updatedCart);
        } catch (error) {
            alert(error.message);
        }
    };

    // Handle add/increment item
    const handleAddItem = async (newItem) => {
        try {
            const url = `${PRODUCT_URL}/shoppingCarts/addItem?customerId=${userId}`;
            console.log(newItem)
            newItem.quantity = 1;
            const response = await fetch(url, {
                method: "POST",
                headers: {"Content-Type": "application/json"},
                body: JSON.stringify({...newItem}),
            });

            if (!response.ok) {
                await handleApiError(response);
            }

            const updatedCart = await response.json();
            console.log(updatedCart)
            setCartData(updatedCart);
        } catch (error) {
            alert(error.message);
        }
    };

    // Handle checkout
    const handleCheckout = async () => {
        if (!address.country || !address.city || !address.street || !address.postalCode) {
            alert("Please fill out all delivery address fields before proceeding to checkout.");
            return;
        }
        try {
            const response = await fetch(`${PRODUCT_URL}/shoppingCarts/${userId}/submit`, {
                method: "POST",
                headers: {"Content-Type": "application/json"},
            });

            if (!response.ok) {
                const errorData = await response.json();
                throw new Error(errorData.message || "An unknown error occurred.");
            }

            const checkoutData = await response.json();
            setCheckoutInfo(checkoutData);
            setProcessing(true);
            setRemainingTime((checkoutData.expiresAt - Date.now()) / 1000);

            setTimeout(() => {
                window.open(checkoutData.checkoutUrl, "_blank")
            }, 50);
        } catch (error) {
            alert(error.message);
        }
    };

    if (loading) {
        return <p>Loading...</p>;
    }

    if (!cartData) {
        return <p>Without shopping cart! Add some product to the cart!</p>;
    }

    if (error && !cartData) {
        return <p>Error: {error}</p>;
    }

    if (checkoutInfo) {
        const totalSeconds = Math.max(0, Math.floor(remainingTime));
        const minutes = Math.floor(totalSeconds / 60);
        const seconds = totalSeconds % 60;
        return (
            <div className="flex flex-col items-center justify-center p-6">
                <h1 className="text-2xl font-bold text-gray-700">Checkout in Progress</h1>
                <p className="text-gray-600 mt-2">
                    You have {minutes}:{seconds.toString().padStart(2, '0')} remaining to complete your checkout.
                </p>
                <a
                    href={checkoutInfo.checkoutUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="mt-4 bg-blue-500 text-white py-2 px-4 rounded-lg hover:bg-blue-600"
                >
                    Go to Checkout
                </a>
            </div>
        );
    }

    const {shoppingCartItems, total, shippingCost, discount, voucherId} = cartData || {};

    return (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 p-6">
            {/* Left Section - Cart Items */}
            <div className="col-span-2 space-y-4">
                <h2 className="text-xl font-semibold text-gray-700">Your Cart</h2>
                {!shoppingCartItems || shoppingCartItems.length === 0 ? (
                    <p className="text-gray-600">Your cart is empty.</p>
                ) : (
                    shoppingCartItems.map((item) => (
                        <div
                            key={item._id}
                            className="border p-4 rounded-lg flex justify-between items-center"
                        >
                            <div>
                                <h3 className="text-lg font-bold">{item.name}</h3>
                                <p className="text-sm text-gray-700">Price: {item.purchasePrice}€</p>
                                <div className="flex items-center">
                                    <span className="px-2">{item.quantity}</span>
                                    <button
                                        onClick={() => handleAddItem(item)}
                                        className="text-gray-600 px-2"
                                    >
                                        +
                                    </button>
                                </div>
                            </div>
                            <button
                                onClick={() => handleRemoveItem(item.id)}
                                className="text-red-500 text-sm"
                            >
                                Remove
                            </button>
                        </div>
                    ))
                )}
            </div>

            {/* Right Section - Summary */}
            {shoppingCartItems && shoppingCartItems.length !== 0 &&
                <div className="flex flex-col gap-6">
                    <div className="bg-gray-100 p-4 rounded-lg shadow-md">
                        <h2 className="text-xl font-semibold text-gray-700">Order Summary</h2>
                        <div className="mt-4">
                            <div className="flex justify-between text-gray-700">
                                <span>Subtotal:</span>
                                <span>{(total).toFixed(2)}€</span>
                            </div>
                            <div className="flex justify-between text-gray-700">
                                <span>Shipping:</span>
                                <span>+{shippingCost}€</span>
                            </div>
                            {voucherId &&
                                <>
                                    <div className="flex justify-between text-gray-700">
                                        <span>Discount:</span>
                                        <span>-{discount}€</span>
                                    </div>
                                    <div className="flex justify-between text-gray-700">
                                        <span>Voucher: {voucherId}</span>
                                        <button
                                            onClick={() => handleRemoveVoucher()}
                                            className="text-red-500 text-sm"
                                        >
                                            (Remove voucher)
                                        </button>
                                    </div>
                                </>
                            }
                            <hr className="my-2"/>
                            <div className="flex justify-between font-semibold text-gray-700">
                                <span>Total:</span>
                                <span>{Math.max(0, total + shippingCost - discount).toFixed(2)}€</span>
                            </div>
                        </div>
                    </div>

                    {/* Voucher input */}
                    {!voucherId &&
                        <div className="bg-gray-100 p-4 rounded-lg shadow-md">
                            <h3 className="text-lg font-semibold text-gray-700">Add Voucher</h3>
                            <div className="flex justify-between text-gray-700">
                                <input
                                    type="number"
                                    value={voucherId}
                                    placeholder="Voucher"
                                    onChange={(e) => setVoucher(e.target.value)}
                                    className="w-full border p-2 rounded-lg"
                                />
                                <div className="ml-2">
                                    <button
                                        onClick={() => handleAddVoucher(voucher)}
                                        className="w-10 bg-green-600 text-white py-2 rounded-3xl hover:bg-green-700"
                                    >
                                        +
                                    </button>
                                </div>
                            </div>
                        </div>
                    }

                    {/* Address Fields */}
                    <div className="bg-gray-100 p-4 rounded-lg shadow-md">
                        <h3 className="text-lg font-semibold text-gray-700">Delivery Address</h3>
                        <div className="space-y-2">
                            <div className="space-y-2">
                                <span>Country:</span>
                                <input
                                    type="text"
                                    value={address.country}
                                    placeholder="Country"
                                    onChange={(e) => handleAddressChange("country", e.target.value)}
                                    className="w-full border p-2 rounded-lg"
                                />
                            </div>
                            <div className="space-y-2">
                                <span>City:</span>
                                <input
                                    type="text"
                                    value={address.city}
                                    placeholder="City"
                                    onChange={(e) => handleAddressChange("city", e.target.value)}
                                    className="w-full border p-2 rounded-lg"
                                />
                            </div>
                            <div className="space-y-2">
                                <span>Street:</span>
                                <input
                                    type="Street"
                                    value={address.street}
                                    placeholder="Street"
                                    onChange={(e) => handleAddressChange("street", e.target.value)}
                                    className="w-full border p-2 rounded-lg"
                                />
                            </div>
                            <div className="space-y-2">
                                <span>Postal Code:</span>
                                <input
                                    type="text"
                                    value={address.postalCode}
                                    placeholder="Postal Code"
                                    onChange={(e) => handleAddressChange("postalCode", e.target.value)}
                                    className="w-full border p-2 rounded-lg"
                                />
                            </div>
                        </div>
                    </div>

                    <button
                        onClick={() => handleCheckout()}
                        className={`mt-4 w-full py-2 rounded-lg ${
                            address.country && address.city && address.street && address.postalCode
                                ? "bg-blue-500 text-white hover:bg-blue-600"
                                : "bg-gray-400 text-gray-700 cursor-not-allowed"
                        }`}
                    >
                        Proceed to Checkout
                    </button>
                </div>
            }
        </div>
    );
}

export default Cart;