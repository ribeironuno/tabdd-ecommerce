import React, { useState } from "react";
import Orders from "../frontoffice/orders/Orders";
import { getOrders } from "../../services/orderService";

const HomeDeliveryOrder = () => {
  const [purchaseStartDate, setPurchaseStartDate] = useState("");
  const [purchaseEndDate, setPurchaseEndDate] = useState("");
  const [preparationTimeFilter, setPreparationTimeFilter] = useState({
    comparison: "lower",
    value: 0,
    unit: "h",
  });
  const [deliveryTimeFilter, setDeliveryTimeFilter] = useState({
    comparison: "lower",
    value: 0,
    unit: "h",
  });
  const [refreshKey, setRefreshKey] = useState(0);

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

  const applyFilters = () => {
    setRefreshKey((prevKey) => prevKey + 1); // Update key to trigger Orders refresh
  };

  return (
    <div className="flex flex-col items-center mt-12">
      <div className="flex flex-col space-y-2">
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
            <option value="lower">Less than</option>
            <option value="higher">More than</option>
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
            <option value="h">Hours</option>
            <option value="d">Days</option>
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
            <option value="lower">Less than</option>
            <option value="higher">More than</option>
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
            <option value="h">Hours</option>
            <option value="d">Days</option>
          </select>
        </div>

        {/* Apply Filters Button */}
        <button
          onClick={applyFilters}
          className="px-4 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600"
        >
          Apply Filters
        </button>
      </div>

      <Orders
        key={refreshKey}
        title={"Orders"}
        getOrders={async (token, page) =>
          getOrders(
            token,
            page,
            purchaseStartDate.split("-").reverse().join("-"),
            purchaseEndDate.split("-").reverse().join("-"),
            preparationTimeFilter.comparison,
            preparationTimeFilter.value,
            preparationTimeFilter.unit,
            deliveryTimeFilter.comparison,
            deliveryTimeFilter.value,
            deliveryTimeFilter.unit
          )
        }
        navigatePath={"/backoffice/deliveryorder/"}
        backoffice={true}
      />
    </div>
  );
};

export default HomeDeliveryOrder;
