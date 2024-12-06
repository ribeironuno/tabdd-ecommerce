import React, { useState } from "react";
import { register as registerRequest } from "../../services/authService";
import { useAuth } from "../../AuthContext";
import { useNavigate } from "react-router-dom";

const Register = () => {
  const [formData, setFormData] = useState({
    vat_number: "",
    name: "",
    email: "",
    password: "",
    address: {
      country: "",
      city: "",
      street: "",
      postal_code: "",
    },
  });

  const [errors, setErrors] = useState({});
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleChange = (e) => {
    const { name, value } = e.target;
    if (name.includes("address.")) {
      const key = name.split(".")[1];
      setFormData((prev) => ({
        ...prev,
        address: {
          ...prev.address,
          [key]: value,
        },
      }));
    } else {
      setFormData((prev) => ({ ...prev, [name]: value }));
    }
  };

  const validate = () => {
    const newErrors = {};
    // Name validation
    if (!formData.name.trim()) {
      newErrors.name = "Name is required.";
    }
    // Email validation
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!formData.email.trim()) {
      newErrors.email = "Email is required.";
    } else if (!emailRegex.test(formData.email)) {
      newErrors.email = "Invalid email format.";
    }
    // Password validation
    if (!formData.password.trim()) {
      newErrors.password = "Password is required.";
    } else if (formData.password.length < 6) {
      newErrors.password = "Password must be at least 6 characters.";
    }
    // Check if other fields are non-empty
    if (!formData.vat_number.trim())
      newErrors.vat_number = "VAT Number is required.";
    if (!formData.address.country.trim())
      newErrors.country = "Country is required.";
    if (!formData.address.city.trim()) newErrors.city = "City is required.";
    if (!formData.address.street.trim())
      newErrors.street = "Street is required.";
    if (!formData.address.postal_code.trim())
      newErrors.postal_code = "Postal Code is required.";

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const isFormValid = () => {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return (
      formData.name.trim() &&
      emailRegex.test(formData.email) &&
      formData.password.length >= 6 &&
      formData.vat_number.trim() &&
      formData.address.country.trim() &&
      formData.address.city.trim() &&
      formData.address.street.trim() &&
      formData.address.postal_code.trim()
    );
  };

  const handleSubmit = async () => {
    try {
      setLoading(true);
      const token = await registerRequest(formData);
      setLoading(false);

      login(token, "customer");
      navigate("/products");
    } catch (error) {
      setLoading(false);
      console.error("Login failed:", error);
    }
  };

  return (
    <div>
      <form
        className="space-y-4 max-w-md mx-auto bg-white p-6 rounded-md shadow-md mt-8"
        onSubmit={(e) => {
          e.preventDefault();
          handleSubmit();
        }}
      >
        <h2 className="text-xl font-bold text-center">Register</h2>
        <div>
          <label
            htmlFor="vat_number"
            className="block text-sm font-medium text-gray-700"
          >
            VAT Number
          </label>
          <input
            type="text"
            id="vat_number"
            name="vat_number"
            placeholder="Enter VAT Number"
            value={formData.vat_number}
            onChange={handleChange}
            className="mt-1 block w-full px-4 py-2 bg-gray-50 border rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-400"
          />
          {errors.vat_number && (
            <p className="text-red-500 text-sm">{errors.vat_number}</p>
          )}
        </div>
        <div>
          <label
            htmlFor="name"
            className="block text-sm font-medium text-gray-700"
          >
            Name
          </label>
          <input
            type="text"
            id="name"
            name="name"
            placeholder="Enter your name"
            value={formData.name}
            onChange={handleChange}
            className="mt-1 block w-full px-4 py-2 bg-gray-50 border rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-400"
          />
          {errors.name && <p className="text-red-500 text-sm">{errors.name}</p>}
        </div>
        <div>
          <label
            htmlFor="email"
            className="block text-sm font-medium text-gray-700"
          >
            Email
          </label>
          <input
            type="email"
            id="email"
            name="email"
            placeholder="Enter your email"
            value={formData.email}
            onChange={handleChange}
            className="mt-1 block w-full px-4 py-2 bg-gray-50 border rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-400"
          />
          {errors.email && (
            <p className="text-red-500 text-sm">{errors.email}</p>
          )}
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
            name="password"
            placeholder="Enter your password"
            value={formData.password}
            onChange={handleChange}
            className="mt-1 block w-full px-4 py-2 bg-gray-50 border rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-400"
          />
          {errors.password && (
            <p className="text-red-500 text-sm">{errors.password}</p>
          )}
        </div>
        <h3 className="text-lg font-semibold mt-4">Address</h3>
        <div>
          <label
            htmlFor="country"
            className="block text-sm font-medium text-gray-700"
          >
            Country
          </label>
          <input
            type="text"
            id="country"
            name="address.country"
            placeholder="Enter your country"
            value={formData.address.country}
            onChange={handleChange}
            className="mt-1 block w-full px-4 py-2 bg-gray-50 border rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-400"
          />
          {errors.country && (
            <p className="text-red-500 text-sm">{errors.country}</p>
          )}
        </div>
        <div>
          <label
            htmlFor="city"
            className="block text-sm font-medium text-gray-700"
          >
            City
          </label>
          <input
            type="text"
            id="city"
            name="address.city"
            placeholder="Enter your city"
            value={formData.address.city}
            onChange={handleChange}
            className="mt-1 block w-full px-4 py-2 bg-gray-50 border rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-400"
          />
          {errors.city && <p className="text-red-500 text-sm">{errors.city}</p>}
        </div>
        <div>
          <label
            htmlFor="street"
            className="block text-sm font-medium text-gray-700"
          >
            Street
          </label>
          <input
            type="text"
            id="street"
            name="address.street"
            placeholder="Enter your street"
            value={formData.address.street}
            onChange={handleChange}
            className="mt-1 block w-full px-4 py-2 bg-gray-50 border rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-400"
          />
          {errors.street && (
            <p className="text-red-500 text-sm">{errors.street}</p>
          )}
        </div>
        <div>
          <label
            htmlFor="postal_code"
            className="block text-sm font-medium text-gray-700"
          >
            Postal Code
          </label>
          <input
            type="text"
            id="postal_code"
            name="address.postal_code"
            placeholder="Enter your postal code"
            value={formData.address.postal_code}
            onChange={handleChange}
            className="mt-1 block w-full px-4 py-2 bg-gray-50 border rounded-md shadow-sm focus:outline-none focus:ring-2 focus:ring-blue-400"
          />
          {errors.postal_code && (
            <p className="text-red-500 text-sm">{errors.postal_code}</p>
          )}
        </div>
        <button
          type="submit"
          disabled={!isFormValid()}
          className={`w-full py-2 rounded-md text-white transition mt-4 ${
            isFormValid()
              ? "bg-blue-500 hover:bg-blue-600"
              : "bg-gray-400 cursor-not-allowed"
          }`}
        >
          Register
        </button>
      </form>
      {loading && (
        <div className="absolute inset-0 flex items-center justify-center bg-white bg-opacity-75">
          <div className="flex flex-col items-center">
            <div className="animate-spin rounded-full h-16 w-16 border-t-4 border-blue-500 border-solid"></div>
            <p className="text-gray-700 mt-4 text-lg">Loading...</p>
          </div>
        </div>
      )}
    </div>
  );
};

export default Register;
