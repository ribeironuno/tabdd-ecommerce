import React, {useEffect, useState} from 'react';
import {Line} from 'react-chartjs-2';
import 'chart.js/auto';
import {getYearStatistics,} from '../../../services/analyticsService';

const Dashboard = () => {
    const [view, setView] = useState('daily'); // 'daily' or 'weekly'
    const [selectedYear, setSelectedYear] = useState(new Date().getFullYear());
    const [data, setData] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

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

    if (loading) return <div className="text-center p-4">Loading...</div>;
    if (error) return <div className="text-center p-4 text-red-500">Error: {error}</div>;

    if (!data || !data.dayDates || !data.weeklyVisits) {
        return <div className="text-center p-4">No data available for the selected year.</div>;
    }

    const dailyChartData = data?.dayDates
        ? {
            labels: data.dayDates.map(day => new Date(day.date).toLocaleDateString()),
            datasets: [
                {
                    label: 'Daily Visits',
                    data: data.dayDates.map(day => day.visits),
                    borderColor: '#4caf50',
                    backgroundColor: 'rgba(76, 175, 80, 0.2)',
                    tension: 0.4,
                    pointStyle: 'circle',
                },
            ],
        }
        : null;

    const weeklyChartData = data?.weeklyVisits
        ? {
            labels: data.weeklyVisits.map(
                week =>
                    `Week ${week.weekNumber} (${new Date(week.startDate).toLocaleDateString()} - ${new Date(week.endDate).toLocaleDateString()})`
            ),
            datasets: [
                {
                    label: 'Weekly Visits',
                    data: data.weeklyVisits.map(week => week.visits),
                    borderColor: '#3f51b5',
                    backgroundColor: 'rgba(63, 81, 181, 0.2)',
                    tension: 0.4,
                    pointStyle: 'rectRounded',
                },
            ],
        }
        : null;

    return (
        <div className="p-6">
            {/* Header */}
            <header className="flex justify-between items-center bg-white shadow-md p-4 rounded-md">
                <h1 className="text-2xl font-bold text-gray-700">Site Visits Dashboard</h1>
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

            {/* Summary Section */}
            <section className="my-6 bg-white p-4 rounded-md shadow-md">
                <h2 className="text-xl font-semibold text-gray-600 mb-2">Summary</h2>
                <p className="text-gray-800 font-medium">Today's Visits: <span
                    className="text-green-600">{data.todayVisits}</span></p>
                <p className="text-gray-800 font-medium">Total Year Visits: <span
                    className="text-blue-600">{data.totalYearVisits}</span></p>
            </section>

            {/* View Buttons */}
            <section className="mb-6">
                <div className="flex space-x-4">
                    <button
                        onClick={() => setView('daily')}
                        className={`px-4 py-2 rounded-md font-semibold text-sm ${
                            view === 'daily'
                                ? 'bg-green-500 text-white'
                                : 'bg-gray-300 text-gray-700 hover:bg-gray-400'
                        }`}
                    >
                        Daily View
                    </button>
                    <button
                        onClick={() => setView('weekly')}
                        className={`px-4 py-2 rounded-md font-semibold text-sm ${
                            view === 'weekly'
                                ? 'bg-blue-500 text-white'
                                : 'bg-gray-300 text-gray-700 hover:bg-gray-400'
                        }`}
                    >
                        Weekly View
                    </button>
                </div>
            </section>

            {/* Chart Section */}
            {dailyChartData &&
                <section className="bg-white p-4 rounded-md shadow-md">
                    {view === 'daily' ? (
                        <Line data={dailyChartData} options={{responsive: true}}/>
                    ) : (
                        <Line data={weeklyChartData} options={{responsive: true}}/>
                    )}
                </section>
            }

        </div>
    );
};

export default Dashboard;