import React, {useEffect, useState} from 'react';
import {Bubble} from 'react-chartjs-2';
import 'chart.js/auto';
import {getGeoLocations,} from '../../../services/analyticsService';

const Dashboard = () => {
    const [selectedYear, setSelectedYear] = useState(new Date().getFullYear());
    const [geoData, setGeoData] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    useEffect(() => {
        const fetchStatistics = async () => {
            setLoading(true);
            setError(null);
            try {
                const geoResponse = await getGeoLocations();
                setGeoData(geoResponse);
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

    const geoChartData = geoData.length
        ? {
            datasets: geoData.map((geo, index) => ({
                label: `Location ${index + 1}`,
                data: [
                    {
                        x: geo.location[0],
                        y: geo.location[1],
                        r: geo.visitCount * 3, // Bubble size
                    },
                ],
                backgroundColor: `rgba(${Math.random() * 255}, ${Math.random() * 255}, ${Math.random() * 255}, 0.7)`,
                hoverBackgroundColor: `rgba(${Math.random() * 255}, ${Math.random() * 255}, ${Math.random() * 255}, 1)`,
            })),
        }
        : null;

    return (
        <div className="p-6">

            <header className="flex justify-between items-center bg-white shadow-md p-4 rounded-md">
                <h1 className="text-2xl font-bold text-gray-700">Visitor's location</h1>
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

            {/* Geo Locations */}
            {geoChartData &&
                <section className="my-6 bg-white p-4 rounded-md shadow-md">
                    <Bubble
                        data={geoChartData}
                        options={{
                            scales: {
                                x: {title: {display: true, text: 'Longitude'}},
                                y: {title: {display: true, text: 'Latitude'}},
                            },
                            plugins: {
                                legend: {
                                    display: false
                                },
                                tooltip: {
                                    callbacks: {
                                        label: context => `Visits: ${context.raw.r / 3}`,
                                    },
                                },
                            },
                        }}
                    />
                </section>
            }
        </div>
    );
};

export default Dashboard;