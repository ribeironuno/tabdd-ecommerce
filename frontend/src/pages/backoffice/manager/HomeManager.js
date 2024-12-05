import React, {useState} from 'react';
import PurchasesHighVoucher from "./PurchasesHighVoucher";
import MonthlyPurchasesVolume from "./MonthlyPurchasesVolume";

const HomeManager = () => {
    const [selectedTab, setSelectedTab] = useState(0);

    const tabs = [
        {id: 0, title: "Higher Voucher Count", content: <PurchasesHighVoucher/>},
        {id: 1, title: "Monthly Purchases Volume", content: <MonthlyPurchasesVolume/>},
    ];

    return (
        <div>
            <h2 className="text-xl font-semibold text-gray-700 mt-6">Home Manager</h2>

            {/* Horizontal Tabs */}
            <div className="flex border-b border-gray-300 mt-4">
                {tabs.map((tab, index) => (
                    <div
                        key={tab.id}
                        className={`cursor-pointer px-4 py-2 text-sm font-medium ${
                            selectedTab === tab.id
                                ? "border-b-2 border-blue-500 text-blue-600"
                                : "text-gray-600 hover:text-gray-800"
                        }`}
                        onClick={() => setSelectedTab(tab.id)}
                    >
                        {tab.title}
                    </div>
                ))}
            </div>

            {/* Tab Content */}
            <div className="mt-4">
                {tabs.map((tab) => (
                    <div
                        key={tab.id}
                        style={{display: selectedTab === tab.id ? "block" : "none"}}
                    >
                        {tab.content}
                    </div>
                ))}
            </div>
        </div>
    );
};


export default HomeManager;