import { useParams } from "react-router-dom";
import React, { useState, useEffect } from "react";
import { getOrder } from "../../../services/orderService";

const statusMap = {
  1: "ACCEPTED",
  2: "IN_PREPARATION",
  3: "SENT",
  4: "IN_TRANSIT",
  5: "DELIVERED",
  6: "SUSPENDED",
};

const formatDate = (dateString) => {
  const options = {
    year: "numeric",
    month: "long",
    day: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  };
  return new Intl.DateTimeFormat("en-US", options).format(new Date(dateString));
};

const Order = () => {
  const { id } = useParams();
  const [order, setOrder] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getOrder("token", id)
      .then((order) => {
        console.log(order);
        setOrder(order);
        setLoading(false);
      })
      .catch((err) => {
        console.error("Error fetching orders:", err);
        setLoading(false);
      });
  }, []);

  if (loading) {
    return (
      <div className="flex flex-col justify-center items-center h-screen">
        <div className="animate-spin rounded-full h-16 w-16 border-t-4 border-blue-500 border-solid"></div>
        <p className="text-gray-700 mt-4 text-lg">Loading orders...</p>
      </div>
    );
  }

  return (
    <div className="container mx-auto p-4">
      <h1 className="text-2xl font-bold mb-4">Order Details</h1>

      <div className="mb-6">
        <h2 className="text-xl font-semibold">General Information</h2>
        <div className="border p-4 rounded bg-gray-50">
          <p>
            <strong>Order ID:</strong> {order.public_id}
          </p>
          <p>
            <strong>Created At:</strong> {formatDate(order.created_at)}
          </p>
          <p>
            <strong>Shipping Code:</strong> {order.shipping_code}
          </p>
          <p>
            <strong>Status:</strong> {statusMap[order.status]}
          </p>
          <p>
            <strong>Total:</strong> ${order.total.toFixed(2)}
          </p>
          <p>
            <strong>Discount:</strong> ${order.discount.toFixed(2)}
          </p>
          <p>
            <strong>Shipping Fee:</strong> ${order.shipping_fee.toFixed(2)}
          </p>
        </div>
      </div>

      <div className="mb-6">
        <h2 className="text-xl font-semibold">Delivery Address</h2>
        <div className="border p-4 rounded bg-gray-50">
          <p>
            <strong>Country:</strong> {order.delivery_address.country}
          </p>
          <p>
            <strong>City:</strong> {order.delivery_address.city}
          </p>
          <p>
            <strong>Street:</strong> {order.delivery_address.street}
          </p>
          <p>
            <strong>Postal Code:</strong> {order.delivery_address.postal_code}
          </p>
        </div>
      </div>

      <div className="mb-6">
        <h2 className="text-xl font-semibold">Order Items</h2>
        <table className="table-auto w-full border-collapse border border-gray-300">
          <thead className="bg-gray-100">
            <tr>
              <th className="border px-4 py-2">Item Name</th>
              <th className="border px-4 py-2">Quantity</th>
              <th className="border px-4 py-2">Unit Price</th>
              <th className="border px-4 py-2">Total Price</th>
            </tr>
          </thead>
          <tbody>
            {order.order_items.map((item) => (
              <tr key={item.item_id}>
                <td className="border px-4 py-2">{item.name}</td>
                <td className="border px-4 py-2">{item.quantity}</td>
                <td className="border px-4 py-2">
                  ${item.unit_sale_price.toFixed(2)}
                </td>
                <td className="border px-4 py-2">
                  ${(item.quantity * item.unit_sale_price).toFixed(2)}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="mb-6">
        <h2 className="text-xl font-semibold">Order Logs</h2>
        <table className="table-auto w-full border-collapse border border-gray-300">
          <thead className="bg-gray-100">
            <tr>
              <th className="border px-4 py-2">Date</th>
              <th className="border px-4 py-2">Status</th>
              <th className="border px-4 py-2">Location</th>
            </tr>
          </thead>
          <tbody>
            {order.order_logs.map((log) => (
              <tr key={log.id}>
                <td className="border px-4 py-2">
                  {formatDate(log.created_at)}
                </td>
                <td className="border px-4 py-2">
                  {statusMap[log.order_status]}
                </td>
                <td className="border px-4 py-2">
                  {log.location.street}, {log.location.city},{" "}
                  {log.location.country} ({log.location.postal_code})
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};

export default Order;
