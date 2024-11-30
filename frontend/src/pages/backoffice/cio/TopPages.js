import React, {useEffect, useState} from 'react';
import 'chart.js/auto';
import {
    getTopPagesByHelpButtonClicks,
    getTopPagesByUserAbandonment,
    getTopPagesByUserTopPages,
    getYearStatistics,
} from '../../../services/analyticsService';
import PageVisitTracker from "../../common/PageVisitTracker";

const Dashboard = () => {
    const [selectedYear, setSelectedYear] = useState(new Date().getFullYear());
    const [data, setData] = useState(null);
    const [popularPages, setPopularPages] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [currentPage, setCurrentPage] = useState(0); // Pagination control
    const [sortBy, setSortBy] = useState('totalVisits'); // Default sort by total visits
    const pageSize = 20; // Number of rows per page


    useEffect(() => {
        const fetchStatistics = async () => {
            setLoading(true);
            setError(null);
            try {
                const statistics = await getYearStatistics(selectedYear);
                setData(statistics);
            } catch (err) {
                setError('Failed to load data.');
            } finally {
                setLoading(false);
            }
        };

        fetchStatistics();
    }, [selectedYear]);

    useEffect(() => {
        const fetchPopularPages = async () => {
            setLoading(true);
            setError(null);
            try {
                let pagesResponse;
                if (sortBy === 'totalVisits') {
                    pagesResponse = await getTopPagesByUserTopPages(currentPage, pageSize);
                } else if (sortBy === 'helpButtonClicks') {
                    pagesResponse = await getTopPagesByHelpButtonClicks(currentPage, pageSize);
                } else if (sortBy === 'userAbandonment') {
                    pagesResponse = await getTopPagesByUserAbandonment(currentPage, pageSize);
                }
                setPopularPages(pagesResponse);
            } catch (err) {
                setError('Failed to load data.');
            } finally {
                setLoading(false);
            }
        };

        fetchPopularPages();
    }, [sortBy, currentPage]);

    if (loading) return <div className="text-center p-4">Loading...</div>;
    if (error) return <div className="text-center p-4 text-red-500">Error: {error}</div>;

    if (!data || !data.dayDates || !data.weeklyVisits) {
        return <div className="text-center p-4">No data available for the selected year.</div>;
    }


    return (
        <div className="p-6">
            <PageVisitTracker/>
            {/* Header */}
            <header className="flex justify-between items-center bg-white shadow-md p-4 rounded-md">
                <h1 className="text-2xl font-bold text-gray-700">Top Pages</h1>
                <select
                    className="px-3 py-2 border border-gray-300 rounded-md"
                    value={selectedYear}
                    onChange={e => setSelectedYear(e.target.value)}
                >
                    {[2023, 2024, 2025].map(year => (
                        <option key={year} value={year}>{year}</option>
                    ))}
                </select>
            </header>

            {/* Most Popular Pages */}
            {popularPages &&
                <section className="my-6 bg-white p-4 rounded-md shadow-md">
                    <div className="flex justify-between items-center mb-4">
                        <select
                            className="px-3 py-2 border border-gray-300 rounded-md"
                            value={sortBy}
                            onChange={(e) => setSortBy(e.target.value)}
                        >
                            <option value="totalVisits">Sort by Total Visits</option>
                            <option value="helpButtonClicks">Sort by Help Button Clicks</option>
                            <option value="userAbandonment">Sort by User Abandonment</option>
                        </select>
                        <div>
                            <h6 className="text-m font-semibold text-gray-600 mb-4">Page: {currentPage + 1}</h6>
                            <h6 className="text-m font-semibold text-gray-600 mb-4">Total
                                page: {popularPages.length}</h6>
                        </div>
                    </div>
                    <table className="table-auto w-full text-left border-collapse border border-gray-300">
                        <thead>
                        <tr className="bg-gray-200">
                            <th className="border border-gray-300 px-4 py-2">Page</th>
                            <th className="border border-gray-300 px-4 py-2">Help Button
                                Clicks {sortBy === 'helpButtonClicks' && '⬆'}</th>
                            <th className="border border-gray-300 px-4 py-2">User
                                Abandonment {sortBy === 'userAbandonment' && '⬆'}</th>
                            <th className="border border-gray-300 px-4 py-2">Total
                                Visits {sortBy === 'totalVisits' && '⬆'}</th>
                        </tr>
                        </thead>
                        <tbody>
                        {popularPages.map(page => (
                            <tr key={page.id} className="border-b border-gray-200">
                                <td className="px-4 py-2">{page.page}</td>
                                <td className="px-4 py-2">{!page.helpButtonClicks ? 0 : page.helpButtonClicks}</td>
                                <td className="px-4 py-2">{!page.userAbandonment ? 0 : page.userAbandonment}</td>
                                <td className="px-4 py-2">{!page.totalVisits ? 0 : page.totalVisits}</td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                    <div className="flex justify-end mt-4">
                        <button
                            onClick={() => setCurrentPage(currentPage - 1)}
                            disabled={currentPage === 0}
                            className="px-4 py-2 mx-2 bg-gray-300 rounded-md hover:bg-gray-400 disabled:opacity-50"
                        >
                            Previous
                        </button>
                        <button
                            onClick={() => setCurrentPage(currentPage + 1)}
                            disabled={!popularPages || popularPages.length === 0}
                            className="px-4 py-2 bg-gray-300 rounded-md hover:bg-gray-400"
                        >
                            Next
                        </button>
                    </div>
                </section>
            }
        </div>
    );
};

export default Dashboard;