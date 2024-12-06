import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";

const statusMap = {
  "OrderStatus.ACCEPTED": { label: "Accepted", color: "bg-green-500" },
  "OrderStatus.IN_PREPARATION": {
    label: "In Preparation",
    color: "bg-yellow-500",
  },
  "OrderStatus.SENT": { label: "Sent", color: "bg-blue-500" },
  "OrderStatus.IN_TRANSIT": { label: "In Transit", color: "bg-purple-500" },
  "OrderStatus.DELIVERED": { label: "Delivered", color: "bg-gray-500" },
  "OrderStatus.SUSPENDED": { label: "Suspended", color: "bg-red-500" },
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

const Orders = ({ getOrders, title, navigatePath, backoffice }) => {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [currentPage, setCurrentPage] = useState(1);
  const [maxPage, setMaxPage] = useState(-1);
  const navigate = useNavigate();

  useEffect(() => {
    getOrders("token", currentPage)
      .then((orders) => {
        if (orders.length === 1) {
          setMaxPage(orders.length);
        }

        setOrders(orders);
        setLoading(false);
      })
      .catch((err) => {
        console.error("Error fetching orders:", err);
        setLoading(false);
      });
  }, []);

  useEffect(() => {
    if (
      currentPage === 1 ||
      currentPage < orders.length - 1 ||
      maxPage !== -1
    ) {
      return;
    }

    getOrders("token", orders.length + 1)
      .then((fetchedOrders) => {
        console.log(orders.concat(fetchedOrders));
        setOrders(orders.concat(fetchedOrders));
      })
      .catch((err) => {
        setMaxPage(orders.length);
      });
  }, [currentPage]);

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
      <h1 className="text-2xl font-bold text-gray-800 mb-4">{title}</h1>
      <div className="overflow-x-auto">
        {orders.length > 0 ? (
          <table className="table-auto w-full border border-gray-200 shadow-lg">
            <thead className="bg-gray-100 text-gray-700">
              <tr>
                <th className="px-4 py-2 border">Order ID</th>
                <th className="px-4 py-2 border">Created At</th>
                <th className="px-4 py-2 border">Shipping Code</th>
                <th className="px-4 py-2 border">Total</th>
                {backoffice && (
                  <>
                    <th className="px-4 py-2 border">
                      {"Preparation Time (h)"}
                    </th>
                    <th className="px-4 py-2 border">{"Delivery Time (h)"}</th>
                  </>
                )}

                <th className="px-4 py-2 border">Status</th>
              </tr>
            </thead>
            <tbody>
              {orders[currentPage - 1].map((order) => (
                <tr
                  key={order.public_id}
                  className="hover:bg-gray-50 cursor-pointer"
                  onClick={() => navigate(`${navigatePath}${order.public_id}`)}
                >
                  <td className="px-4 py-2 border text-center">
                    {order.public_id}
                  </td>
                  <td className="px-4 py-2 border text-center">
                    {formatDate(order.created_at)}
                  </td>
                  <td className="px-4 py-2 border text-center">
                    {order.shipping_code}
                  </td>
                  <td className="px-4 py-2 border text-center">
                    ${order.total}
                  </td>
                  {backoffice && (
                    <>
                      <td className="px-4 py-2 border text-center">
                        {statusMap[order.status].label !== "Suspended"
                          ? `${order.preparation_time_h}h`
                          : "-"}
                      </td>
                      <td className="px-4 py-2 border text-center">
                        {statusMap[order.status].label !== "Suspended"
                          ? `${order.delivery_time_h}h`
                          : "-"}
                      </td>
                    </>
                  )}
                  <td className="px-4 py-2 border text-center">
                    {statusMap[order.status] ? (
                      <span
                        className={`px-2 py-1 rounded text-white ${
                          statusMap[order.status].color
                        }`}
                      >
                        {statusMap[order.status].label}
                      </span>
                    ) : (
                      <span className="px-2 py-1 rounded text-white bg-gray-400">
                        Unknown
                      </span>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        ) : (
          <span>Empty</span>
        )}
      </div>

      {orders.length > 0 && (
        <div className="flex justify-between items-center mt-4">
          <button
            onClick={() => setCurrentPage(currentPage - 1)}
            className={`px-4 py-2 bg-gray-200 rounded hover:bg-gray-300 ${
              currentPage === 1 ? "opacity-50 cursor-not-allowed" : ""
            }`}
            disabled={currentPage === 1}
          >
            Previous
          </button>
          <span className="text-gray-700">
            Page <span className="font-semibold">{currentPage}</span>
          </span>
          <button
            onClick={() => setCurrentPage(currentPage + 1)}
            className={`px-4 py-2 bg-gray-200 rounded hover:bg-gray-300 ${
              currentPage === maxPage ? "opacity-50 cursor-not-allowed" : ""
            }`}
            disabled={currentPage === maxPage}
          >
            Next
          </button>
        </div>
      )}
    </div>
  );
};

export default Orders;
