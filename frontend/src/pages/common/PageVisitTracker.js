import {useEffect} from 'react';
import {useLocation} from 'react-router-dom';
import {registerVisit} from '../../services/analyticsService';

const PageVisitTracker = () => {
    const location = useLocation();
    const pageName = location.pathname;

    useEffect(() => {
        const trackVisit = async () => {
            try {
                if (!navigator.geolocation) {
                    console.warn('Geolocation is not supported by your browser');
                    return;
                }

                navigator.geolocation.getCurrentPosition(
                    async (position) => {
                        try {
                            const payload = {
                                page: pageName.startsWith('/') ? pageName.slice(1) : pageName,
                                latitude: position.coords.latitude,
                                longitude: position.coords.longitude
                            };

                            registerVisit(payload)
                            console.log('Visit tracked successfully', payload);
                        } catch (err) {
                            console.error('Failed to send visit data:', err);
                        }
                    },
                    (error) => {
                        console.warn("Geolocation error:", error.message);

                        registerVisit({
                            page: pageName.startsWith('/') ? pageName.slice(1) : pageName,
                            latitude: null,
                            longitude: null
                        });
                    }
                );

            } catch (err) {
                console.error('Failed to track visit:', err);
            }
        };

        trackVisit();
    }, [pageName]);

    return null;
};

export default PageVisitTracker;