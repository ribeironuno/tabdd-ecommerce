import React, { useState } from "react";
import Orders from "../frontoffice/orders/Orders";
import { getOrders } from "../../services/orderService";

const HomeDeliveryOrder = () => {
  const [searchQuery, setSearchQuery] = useState("");
  const [filterValue, setFilterValue] = useState("");
  const [purchaseStartDate, setPurchaseStartDate] = useState("");
  const [purchaseEndDate, setPurchaseEndDate] = useState("");
  const [preparationTimeFilter, setPreparationTimeFilter] = useState({
    comparison: "less than",
    value: 0,
    unit: "hours",
  });
  const [deliveryTimeFilter, setDeliveryTimeFilter] = useState({
    comparison: "less than",
    value: 0,
    unit: "hours",
  });

  const handleSearchChange = (event) => {
    setSearchQuery(event.target.value);
  };

  const handleFilterChange = (event) => {
    setFilterValue(event.target.value);
  };

  const handleStartDateChange = (event) => {
    setPurchaseStartDate(event.target.value);
  };

  const handleEndDateChange = (event) => {
    setPurchaseEndDate(event.target.value);
  };

  const handleTimeFilterChange = (key, value, filter) => {
    if (filter === "preparation") {
      setPreparationTimeFilter((prev) => ({
        ...prev,
        [key]: value,
      }));
    } else {
      setDeliveryTimeFilter((prev) => ({
        ...prev,
        [key]: value,
      }));
    }
  };

  return (
    <div className="flex flex-col items-center mt-12">
      <div className="flex flex-col space-y-2">
        {/* Search Input */}
        <input
          type="text"
          placeholder="Search orders..."
          value={searchQuery}
          onChange={handleSearchChange}
          className="px-4 py-2 border border-gray-300 rounded-md w-64"
        />

        {/* Select Filter */}
        <select
          value={filterValue}
          onChange={handleFilterChange}
          className="px-4 py-2 border border-gray-300 rounded-md w-40"
        >
          <option value="">All</option>
          <option value="pending">Pending</option>
          <option value="completed">Completed</option>
          <option value="cancelled">Cancelled</option>
        </select>

        {/* Date Range Filter */}
        <div className="flex space-x-4 items-center">
          <span className="font-light">Purchased From</span>
          <input
            type="date"
            value={purchaseStartDate}
            onChange={handleStartDateChange}
            className="px-4 py-2 border border-gray-300 rounded-md"
          />
          <span className="text-gray-500">to</span>
          <input
            type="date"
            value={purchaseEndDate}
            onChange={handleEndDateChange}
            className="px-4 py-2 border border-gray-300 rounded-md"
          />
        </div>

        {/* Preparation Time Filter */}
        <div className="flex items-center space-x-4">
          <span className="font-light">Preparation Time</span>

          <select
            value={preparationTimeFilter.comparison}
            onChange={(e) =>
              handleTimeFilterChange(
                "comparison",
                e.target.value,
                "preparation"
              )
            }
            className="px-4 py-2 border border-gray-300 rounded-md w-40"
          >
            <option value="less than">Less than</option>
            <option value="more than">More than</option>
          </select>

          <input
            type="number"
            value={preparationTimeFilter.value}
            onChange={(e) =>
              handleTimeFilterChange(
                "value",
                Math.max(1, parseInt(e.target.value, 10) || 1),
                "preparation"
              )
            }
            className="px-4 py-2 border border-gray-300 rounded-md w-20"
            min="1"
          />

          <select
            value={preparationTimeFilter.unit}
            onChange={(e) =>
              handleTimeFilterChange("unit", e.target.value, "preparation")
            }
            className="px-4 py-2 border border-gray-300 rounded-md w-40"
          >
            <option value="hours">Hours</option>
            <option value="days">Days</option>
          </select>
        </div>

        {/* Delivery Time Filter */}
        <div className="flex items-center space-x-4">
          <span className="font-light">Delivery Time</span>

          <select
            value={deliveryTimeFilter.comparison}
            onChange={(e) =>
              handleTimeFilterChange("comparison", e.target.value, "delivery")
            }
            className="px-4 py-2 border border-gray-300 rounded-md w-40"
          >
            <option value="less than">Less than</option>
            <option value="more than">More than</option>
          </select>

          <input
            type="number"
            value={deliveryTimeFilter.value}
            onChange={(e) =>
              handleTimeFilterChange(
                "value",
                Math.max(1, parseInt(e.target.value, 10) || 1),
                "delivery"
              )
            }
            className="px-4 py-2 border border-gray-300 rounded-md w-20"
            min="1"
          />

          <select
            value={deliveryTimeFilter.unit}
            onChange={(e) =>
              handleTimeFilterChange("unit", e.target.value, "delivery")
            }
            className="px-4 py-2 border border-gray-300 rounded-md w-40"
          >
            <option value="hours">Hours</option>
            <option value="days">Days</option>
          </select>
        </div>

        {/* Apply Filters Button */}
        <button className="px-4 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600">
          Apply Filters
        </button>
      </div>

      <Orders
        title={"Orders"}
        getOrders={async (token, page) => getOrders(token, page)}
        navigatePath={"/backoffice/deliveryorder/"}
      />
    </div>
  );
};

export default HomeDeliveryOrder;
