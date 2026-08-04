/**
 * SaFar Hotel Booking Application - Agoda-Style JS Engine
 */

document.addEventListener('DOMContentLoaded', () => {
    // State
    const BASE_URL = (window.location.origin && window.location.origin.startsWith('http')) ? window.location.origin : 'http://localhost:8080';
    let currentUser = JSON.parse(localStorage.getItem('safar_user_info')) || null;
    let jwtToken = localStorage.getItem('safar_jwt_token') || '';
    let currentHotels = [];
    let selectedHotel = null;

    // DOM Elements
    const navExplore = document.getElementById('nav-explore');
    const navMyBookings = document.getElementById('nav-my-bookings');
    const navAdmin = document.getElementById('nav-admin');
    const userActions = document.getElementById('user-actions');
    const userProfileMenu = document.getElementById('user-profile-menu');
    const userDisplayName = document.getElementById('user-display-name');
    const userDisplayRole = document.getElementById('user-display-role');
    const userAvatar = document.getElementById('user-avatar');
    const btnLogout = document.getElementById('btn-logout');

    const mainView = document.getElementById('main-view');
    const myBookingsView = document.getElementById('my-bookings-view');
    const hotelsGrid = document.getElementById('hotels-grid');
    const resultsCountTitle = document.getElementById('results-count-title');
    const bookingsList = document.getElementById('bookings-list');

    // Search Controls
    const searchCity = document.getElementById('search-city');
    const searchCheckin = document.getElementById('search-checkin');
    const searchCheckout = document.getElementById('search-checkout');
    const searchGuests = document.getElementById('search-guests');
    const searchRooms = document.getElementById('search-rooms');
    const btnSearchHotels = document.getElementById('btn-search-hotels');

    // Filters
    const filterMinPrice = document.getElementById('filter-min-price');
    const filterMaxPrice = document.getElementById('filter-max-price');
    const btnResetFilters = document.getElementById('btn-reset-filters');
    const sortHotels = document.getElementById('sort-hotels');
    const starBtns = document.querySelectorAll('.star-btn');
    let selectedMinRating = 0;

    // Modals
    const authModal = document.getElementById('auth-modal');
    const hotelModal = document.getElementById('hotel-modal');
    const adminModal = document.getElementById('admin-modal');

    const btnLoginModal = document.getElementById('btn-login-modal');
    const btnRegisterModal = document.getElementById('btn-register-modal');

    const btnCloseAuthModal = document.getElementById('btn-close-auth-modal');
    const btnCloseHotelModal = document.getElementById('btn-close-hotel-modal');
    const btnCloseAdminModal = document.getElementById('btn-close-admin-modal');

    // Forms
    const tabLogin = document.getElementById('tab-login');
    const tabRegister = document.getElementById('tab-register');
    const formLogin = document.getElementById('form-login');
    const formRegister = document.getElementById('form-register');
    const loginError = document.getElementById('login-error');
    const regError = document.getElementById('reg-error');

    const formAddHotel = document.getElementById('form-add-hotel');
    const tabAddHotel = document.getElementById('tab-add-hotel');
    const tabManageUsers = document.getElementById('tab-manage-users');
    const panelManageUsers = document.getElementById('panel-manage-users');
    const usersAdminList = document.getElementById('users-admin-list');

    // Initialize Default Dates (Today & +3 Days)
    const today = new Date();
    const futureDate = new Date();
    futureDate.setDate(today.getDate() + 3);

    searchCheckin.value = today.toISOString().split('T')[0];
    searchCheckout.value = futureDate.toISOString().split('T')[0];

    // Initial Setup
    updateUserAuthState();
    loadAllHotels();

    // Event Listeners: Navigation
    navExplore.addEventListener('click', (e) => {
        e.preventDefault();
        navExplore.classList.add('active');
        navMyBookings.classList.remove('active');
        if (navAdmin) navAdmin.classList.remove('active');
        mainView.style.display = 'grid';
        myBookingsView.style.display = 'none';
    });

    navMyBookings.addEventListener('click', (e) => {
        e.preventDefault();
        if (!jwtToken || !currentUser) {
            openAuthModal('login');
            return;
        }
        navExplore.classList.remove('active');
        navMyBookings.classList.add('active');
        if (navAdmin) navAdmin.classList.remove('active');
        mainView.style.display = 'none';
        myBookingsView.style.display = 'block';
        loadUserBookings();
    });

    if (navAdmin) {
        navAdmin.addEventListener('click', (e) => {
            e.preventDefault();
            adminModal.style.display = 'flex';
        });
    }

    // Auth Modals Toggle
    btnLoginModal.addEventListener('click', () => openAuthModal('login'));
    btnRegisterModal.addEventListener('click', () => openAuthModal('register'));
    btnCloseAuthModal.addEventListener('click', () => authModal.style.display = 'none');
    btnCloseHotelModal.addEventListener('click', () => hotelModal.style.display = 'none');
    btnCloseAdminModal.addEventListener('click', () => adminModal.style.display = 'none');

    tabLogin.addEventListener('click', () => {
        tabLogin.classList.add('active');
        tabRegister.classList.remove('active');
        formLogin.classList.add('active');
        formRegister.classList.remove('active');
    });

    tabRegister.addEventListener('click', () => {
        tabRegister.classList.add('active');
        tabLogin.classList.remove('active');
        formRegister.classList.add('active');
        formLogin.classList.remove('active');
    });

    btnLogout.addEventListener('click', () => {
        jwtToken = '';
        currentUser = null;
        localStorage.removeItem('safar_jwt_token');
        localStorage.removeItem('safar_user_info');
        updateUserAuthState();
        navExplore.click();
    });

    // Star Filters
    starBtns.forEach(btn => {
        btn.addEventListener('click', () => {
            starBtns.forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            selectedMinRating = parseInt(btn.getAttribute('data-stars')) || 0;
            executeSearch();
        });
    });

    btnResetFilters.addEventListener('click', () => {
        searchCity.value = '';
        filterMinPrice.value = '';
        filterMaxPrice.value = '';
        selectedMinRating = 0;
        starBtns.forEach(b => b.classList.remove('active'));
        starBtns[0].classList.add('active');
        document.querySelectorAll('.filter-amenity').forEach(cb => cb.checked = false);
        loadAllHotels();
    });

    btnSearchHotels.addEventListener('click', () => executeSearch());
    sortHotels.addEventListener('change', () => renderHotelsList(currentHotels));

    // Form Submit: Login
    formLogin.addEventListener('submit', async (e) => {
        e.preventDefault();
        loginError.textContent = '';
        const email = document.getElementById('login-email').value.trim();
        const password = document.getElementById('login-password').value;

        try {
            const res = await fetch(`${BASE_URL}/auth/login`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ email, password })
            });

            if (!res.ok) {
                const errData = await res.json().catch(() => ({}));
                throw new Error(errData.message || 'Invalid email or password credentials');
            }

            const data = await res.json();
            jwtToken = data.token;
            localStorage.setItem('safar_jwt_token', jwtToken);

            // Fetch user profile or infer info
            currentUser = {
                id: data.id || extractUserIdFromToken(jwtToken) || 1,
                email: email,
                firstName: data.firstName || email.split('@')[0],
                lastName: data.lastName || '',
                role: data.role || 'USER'
            };
            localStorage.setItem('safar_user_info', JSON.stringify(currentUser));

            updateUserAuthState();
            authModal.style.display = 'none';
        } catch (err) {
            loginError.textContent = err.message;
        }
    });

    // Form Submit: Register
    formRegister.addEventListener('submit', async (e) => {
        e.preventDefault();
        regError.textContent = '';
        const payload = {
            firstName: document.getElementById('reg-firstname').value.trim(),
            lastName: document.getElementById('reg-lastname').value.trim(),
            email: document.getElementById('reg-email').value.trim(),
            password: document.getElementById('reg-password').value,
            phoneNumber: document.getElementById('reg-phone').value.trim(),
            country: document.getElementById('reg-country').value.trim()
        };

        try {
            const res = await fetch(`${BASE_URL}/auth/register`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });

            if (!res.ok) {
                const errData = await res.json().catch(() => ({}));
                throw new Error(errData.message || 'Registration failed. Please check form inputs.');
            }

            const data = await res.json();
            jwtToken = data.token;
            localStorage.setItem('safar_jwt_token', jwtToken);

            currentUser = {
                id: data.id || 1,
                email: payload.email,
                firstName: payload.firstName,
                lastName: payload.lastName,
                role: 'USER'
            };
            localStorage.setItem('safar_user_info', JSON.stringify(currentUser));

            updateUserAuthState();
            authModal.style.display = 'none';
        } catch (err) {
            regError.textContent = err.message;
        }
    });

    // Form Submit: Admin Add Hotel
    formAddHotel.addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = {
            name: document.getElementById('hotel-name').value.trim(),
            starRating: parseInt(document.getElementById('hotel-stars').value),
            description: document.getElementById('hotel-description').value.trim(),
            address: document.getElementById('hotel-address').value.trim(),
            city: document.getElementById('hotel-city').value.trim(),
            country: document.getElementById('hotel-country').value.trim(),
            latitude: 25.7617,
            longitude: -80.1918,
            pricePerNight: parseFloat(document.getElementById('hotel-price').value),
            totalRooms: parseInt(document.getElementById('hotel-rooms').value),
            maxGuestsPerRoom: parseInt(document.getElementById('hotel-max-guests').value),
            checkInTime: document.getElementById('hotel-checkin-time').value + ':00',
            checkOutTime: document.getElementById('hotel-checkout-time').value + ':00',
            ownerId: parseInt(document.getElementById('hotel-owner-id').value) || 1,
            amenityIds: [1, 2, 3]
        };

        try {
            const res = await fetch(`${BASE_URL}/hotels`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${jwtToken}`
                },
                body: JSON.stringify(payload)
            });

            if (!res.ok) throw new Error('Failed to create hotel property. Require ADMIN role.');

            alert('Hotel published successfully!');
            adminModal.style.display = 'none';
            loadAllHotels();
        } catch (err) {
            alert(err.message);
        }
    });

    // Admin Tabs
    tabAddHotel.addEventListener('click', () => {
        tabAddHotel.classList.add('active');
        tabManageUsers.classList.remove('active');
        formAddHotel.classList.add('active');
        panelManageUsers.classList.remove('active');
    });

    tabManageUsers.addEventListener('click', () => {
        tabManageUsers.classList.add('active');
        tabAddHotel.classList.remove('active');
        panelManageUsers.classList.add('active');
        formAddHotel.classList.remove('active');
        loadUsersAdminList();
    });

    // Helper: Update Auth Navigation UI
    function updateUserAuthState() {
        if (jwtToken && currentUser) {
            userActions.style.display = 'none';
            userProfileMenu.style.display = 'flex';
            userDisplayName.textContent = `${currentUser.firstName} ${currentUser.lastName}`.trim();
            userDisplayRole.textContent = currentUser.role || 'Guest';
            userAvatar.textContent = (currentUser.firstName || 'U')[0].toUpperCase();

            if (currentUser.role === 'ADMIN' || currentUser.role === 'ROLE_ADMIN') {
                if (navAdmin) navAdmin.style.display = 'inline-block';
            } else {
                if (navAdmin) navAdmin.style.display = 'none';
            }
        } else {
            userActions.style.display = 'flex';
            userProfileMenu.style.display = 'none';
            if (navAdmin) navAdmin.style.display = 'none';
        }
    }

    function openAuthModal(mode = 'login') {
        authModal.style.display = 'flex';
        if (mode === 'login') {
            tabLogin.click();
        } else {
            tabRegister.click();
        }
    }

    // API: Fetch All Hotels
    async function loadAllHotels() {
        hotelsGrid.innerHTML = `
            <div class="loading-state">
                <div class="spinner"></div>
                <p>Loading luxury hotels & deals...</p>
            </div>`;

        try {
            const res = await fetch(`${BASE_URL}/hotels`);
            if (!res.ok) throw new Error('Failed to load hotels');

            currentHotels = await res.json();
            renderHotelsList(currentHotels);
        } catch (err) {
            hotelsGrid.innerHTML = `<p class="loading-state">Error loading hotels. Make sure Spring Boot backend is running at ${BASE_URL}</p>`;
        }
    }

    // API: Search Hotels with Filters
    async function executeSearch() {
        hotelsGrid.innerHTML = `
            <div class="loading-state">
                <div class="spinner"></div>
                <p>Searching matching hotels...</p>
            </div>`;

        const queryParams = [];

        const cityVal = searchCity.value.trim();
        if (cityVal) queryParams.push(`city=${encodeURIComponent(cityVal)}`);

        const checkInVal = searchCheckin.value;
        if (checkInVal) queryParams.push(`checkIn=${encodeURIComponent(checkInVal)}`);

        const checkOutVal = searchCheckout.value;
        if (checkOutVal) queryParams.push(`checkOut=${encodeURIComponent(checkOutVal)}`);

        const guestsVal = searchGuests.value;
        if (guestsVal) queryParams.push(`guests=${encodeURIComponent(guestsVal)}`);

        const roomsVal = searchRooms.value;
        if (roomsVal) queryParams.push(`roomsRequested=${encodeURIComponent(roomsVal)}`);

        const minP = filterMinPrice.value.trim();
        if (minP) queryParams.push(`minPrice=${encodeURIComponent(minP)}`);

        const maxP = filterMaxPrice.value.trim();
        if (maxP) queryParams.push(`maxPrice=${encodeURIComponent(maxP)}`);

        if (selectedMinRating > 0) queryParams.push(`minRating=${selectedMinRating}`);

        const checkedAmenities = Array.from(document.querySelectorAll('.filter-amenity:checked')).map(cb => cb.value);
        if (checkedAmenities.length > 0) {
            checkedAmenities.forEach(aId => queryParams.push(`amenityIds=${aId}`));
        }

        const queryString = queryParams.length > 0 ? `?${queryParams.join('&')}` : '';

        try {
            const res = await fetch(`${BASE_URL}/hotels/search${queryString}`);
            if (!res.ok) throw new Error('Search failed');

            currentHotels = await res.json();
            renderHotelsList(currentHotels);
        } catch (err) {
            hotelsGrid.innerHTML = `<p class="loading-state">No matching hotels found or server error.</p>`;
        }
    }

    // Render Hotel Cards Grid
    function renderHotelsList(hotels) {
        if (!hotels || hotels.length === 0) {
            resultsCountTitle.textContent = `0 Properties Found`;
            hotelsGrid.innerHTML = `<div class="loading-state"><h3>No hotels found matching your search.</h3><p>Try adjusting your destination city, date range, or price filters.</p></div>`;
            return;
        }

        // Apply Client-Side Sort
        const sortVal = sortHotels.value;
        const sorted = [...hotels];
        if (sortVal === 'price-low') sorted.sort((a, b) => (a.pricePerNight || a.minPrice) - (b.pricePerNight || b.minPrice));
        if (sortVal === 'price-high') sorted.sort((a, b) => (b.pricePerNight || b.minPrice) - (a.pricePerNight || a.minPrice));
        if (sortVal === 'rating') sorted.sort((a, b) => (b.starRating || b.rating || 0) - (a.starRating || a.rating || 0));

        resultsCountTitle.textContent = `${sorted.length} Properties Available`;

        // Unsplash luxury hotel background images pool
        const images = [
            'https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=600&q=80',
            'https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?auto=format&fit=crop&w=600&q=80',
            'https://images.unsplash.com/photo-1542314831-068cd1dbfeeb?auto=format&fit=crop&w=600&q=80',
            'https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?auto=format&fit=crop&w=600&q=80'
        ];

        hotelsGrid.innerHTML = sorted.map((hotel, idx) => {
            const price = hotel.pricePerNight || hotel.minPrice || 199.00;
            const stars = '★'.repeat(hotel.starRating || 5);
            const img = images[idx % images.length];

            return `
                <div class="hotel-card">
                    <div class="hotel-thumb" style="background-image: url('${img}');">
                        <span class="hotel-badge">Featured Stay</span>
                    </div>
                    <div class="hotel-details">
                        <div>
                            <div class="hotel-title-row">
                                <h3>${escapeHtml(hotel.name)}</h3>
                                <span class="stars">${stars}</span>
                            </div>
                            <div class="location-text">📍 ${escapeHtml(hotel.city || 'City Center')}, ${escapeHtml(hotel.country || '')}</div>
                            <p style="font-size: 0.85rem; color: var(--text-muted); margin-top: 0.4rem;">${escapeHtml((hotel.description || 'Luxurious stay with excellent amenities.').substring(0, 110))}...</p>
                        </div>
                        <div class="amenities-pills">
                            <span class="pill">📶 Free WiFi</span>
                            <span class="pill">🏊 Swimming Pool</span>
                            <span class="pill">🍳 Free Breakfast</span>
                        </div>
                    </div>
                    <div class="hotel-pricing">
                        <div class="rating-badge">
                            <div>
                                <div style="font-size: 0.85rem; font-weight: 700;">Exceptional</div>
                                <div style="font-size: 0.7rem; color: var(--text-muted);">From 120 reviews</div>
                            </div>
                            <span class="rating-score">9.2</span>
                        </div>
                        <div>
                            <div class="price-tag">$${price.toFixed(2)}</div>
                            <div class="price-sub">per night (excl. taxes)</div>
                            <button type="button" class="btn btn-primary-agoda btn-sm btn-view-hotel" data-id="${hotel.id}" style="margin-top: 0.75rem; width: 100%;">View & Book</button>
                        </div>
                    </div>
                </div>`;
        }).join('');

        // Attach Click to "View & Book" Buttons
        document.querySelectorAll('.btn-view-hotel').forEach(btn => {
            btn.addEventListener('click', () => {
                const id = btn.getAttribute('data-id');
                openHotelDetailsModal(id);
            });
        });
    }

    // Open Hotel Details & Booking Modal
    async function openHotelDetailsModal(hotelId) {
        hotelModal.style.display = 'flex';
        const modalBody = document.getElementById('hotel-modal-body');
        modalBody.innerHTML = `<div class="loading-state"><div class="spinner"></div><p>Fetching property details & pricing...</p></div>`;

        try {
            const res = await fetch(`${BASE_URL}/hotels/${hotelId}`);
            if (!res.ok) throw new Error('Could not load hotel details');
            selectedHotel = await res.json();

            // Fetch reviews
            const reviewsRes = await fetch(`${BASE_URL}/reviews`);
            const allReviews = reviewsRes.ok ? await reviewsRes.json() : [];
            const hotelReviews = allReviews.filter(r => r.hotel && r.hotel.id == hotelId);

            const price = selectedHotel.pricePerNight || 200.00;
            const stars = '★'.repeat(selectedHotel.starRating || 5);

            modalBody.innerHTML = `
                <div style="display: grid; grid-template-columns: 1fr 340px; gap: 2rem;">
                    <div>
                        <h2 style="font-size: 1.75rem; font-weight: 800;">${escapeHtml(selectedHotel.name)} <span class="stars">${stars}</span></h2>
                        <p style="color: var(--text-muted); font-size: 0.9rem; margin-bottom: 1rem;">📍 ${escapeHtml(selectedHotel.address)}, ${escapeHtml(selectedHotel.city)}, ${escapeHtml(selectedHotel.country)}</p>

                        <div style="border-radius: var(--border-radius-md); overflow: hidden; height: 260px; background: url('https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=1000&q=80') center/cover; margin-bottom: 1.5rem;"></div>

                        <h3 style="font-size: 1.1rem; font-weight: 700; margin-bottom: 0.5rem;">About Property</h3>
                        <p style="font-size: 0.95rem; color: var(--text-main); line-height: 1.6; margin-bottom: 1.5rem;">${escapeHtml(selectedHotel.description)}</p>

                        <h3 style="font-size: 1.1rem; font-weight: 700; margin-bottom: 0.5rem;">Hotel Schedule</h3>
                        <p style="font-size: 0.9rem; color: var(--text-muted); margin-bottom: 1.5rem;">Check-in: <strong>${selectedHotel.checkInTime || '14:00'}</strong> | Check-out: <strong>${selectedHotel.checkOutTime || '11:00'}</strong></p>

                        <!-- Guest Reviews Section -->
                        <div style="border-top: 1px solid var(--border-color); padding-top: 1.5rem;">
                            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 1rem;">
                                <h3 style="font-size: 1.1rem; font-weight: 700;">Guest Reviews (${hotelReviews.length})</h3>
                                <button type="button" class="btn btn-sm btn-outline-light" id="btn-add-review-toggle" style="color: var(--agoda-blue); border-color: var(--agoda-blue);">+ Write Review</button>
                            </div>

                            <!-- Submit Review Form -->
                            <form id="form-submit-review" style="display: none; background: var(--bg-secondary); padding: 1rem; border-radius: var(--border-radius-md); margin-bottom: 1rem;">
                                <div class="form-group" style="margin-bottom: 0.5rem;">
                                    <label>Star Rating (1 to 5)</label>
                                    <select id="review-rating">
                                        <option value="5" selected>5 Stars - Excellent</option>
                                        <option value="4">4 Stars - Very Good</option>
                                        <option value="3">3 Stars - Average</option>
                                        <option value="2">2 Stars - Poor</option>
                                    </select>
                                </div>
                                <div class="form-group" style="margin-bottom: 0.5rem;">
                                    <label>Your Review Comment</label>
                                    <textarea id="review-comment" rows="2" placeholder="Share your experience at this hotel..." required></textarea>
                                </div>
                                <button type="submit" class="btn btn-primary-agoda btn-sm">Submit Guest Review</button>
                            </form>

                            <div class="reviews-list">
                                ${hotelReviews.length === 0 ? '<p style="color: var(--text-muted); font-size: 0.85rem;">No reviews submitted yet. Be the first to review!</p>' : hotelReviews.map(r => `
                                    <div style="background: var(--bg-secondary); padding: 0.85rem; border-radius: var(--border-radius-sm); margin-bottom: 0.5rem;">
                                        <div style="display: flex; justify-content: space-between; font-weight: 600; font-size: 0.85rem;">
                                            <span>Guest Rating</span>
                                            <span style="color: var(--agoda-yellow);">${'★'.repeat(r.rating || 5)}</span>
                                        </div>
                                        <p style="font-size: 0.85rem; color: var(--text-main); margin-top: 0.25rem;">"${escapeHtml(r.comment)}"</p>
                                    </div>`).join('')}
                            </div>
                        </div>
                    </div>

                    <!-- Instant Booking Sidebar Card -->
                    <div style="background: var(--bg-secondary); padding: 1.5rem; border-radius: var(--border-radius-md); height: fit-content; border: 1px solid var(--border-color);">
                        <div style="display: flex; justify-content: space-between; align-items: baseline; margin-bottom: 1rem;">
                            <span style="font-size: 1.5rem; font-weight: 800; color: var(--agoda-blue-dark);">$${price.toFixed(2)}</span>
                            <span style="font-size: 0.8rem; color: var(--text-muted);">/ night</span>
                        </div>

                        <form id="form-instant-book">
                            <div class="form-group" style="margin-bottom: 0.75rem;">
                                <label>Check-in Date</label>
                                <input type="date" id="book-checkin" value="${searchCheckin.value}" required />
                            </div>
                            <div class="form-group" style="margin-bottom: 0.75rem;">
                                <label>Check-out Date</label>
                                <input type="date" id="book-checkout" value="${searchCheckout.value}" required />
                            </div>
                            <div class="form-row" style="margin-bottom: 1rem;">
                                <div class="form-group">
                                    <label>Guests</label>
                                    <input type="number" id="book-guests" value="2" min="1" max="${selectedHotel.maxGuestsPerRoom || 4}" required />
                                </div>
                                <div class="form-group">
                                    <label>Rooms</label>
                                    <input type="number" id="book-rooms" value="1" min="1" max="5" required />
                                </div>
                            </div>

                            <button type="submit" class="btn btn-primary-agoda btn-block" style="font-size: 1rem; padding: 0.75rem;">Confirm & Reserve Room</button>
                        </form>
                    </div>
                </div>`;

            // Review Form Toggle
            const btnAddReviewToggle = document.getElementById('btn-add-review-toggle');
            const formSubmitReview = document.getElementById('form-submit-review');
            btnAddReviewToggle.addEventListener('click', () => {
                formSubmitReview.style.display = formSubmitReview.style.display === 'none' ? 'block' : 'none';
            });

            // Submit Review Handler
            formSubmitReview.addEventListener('submit', async (e) => {
                e.preventDefault();
                const rating = parseInt(document.getElementById('review-rating').value);
                const comment = document.getElementById('review-comment').value.trim();

                const reviewPayload = {
                    rating: rating,
                    comment: comment,
                    hotel: { id: parseInt(hotelId) },
                    user: { id: currentUser ? currentUser.id : 1 }
                };

                try {
                    const revRes = await fetch(`${BASE_URL}/reviews`, {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify(reviewPayload)
                    });

                    if (!revRes.ok) throw new Error('Failed to post review');

                    alert('Thank you! Your review has been submitted.');
                    openHotelDetailsModal(hotelId);
                } catch (err) {
                    alert(err.message);
                }
            });

            // Submit Booking Handler
            document.getElementById('form-instant-book').addEventListener('submit', async (e) => {
                e.preventDefault();
                if (!jwtToken || !currentUser) {
                    hotelModal.style.display = 'none';
                    openAuthModal('login');
                    return;
                }

                const bookingPayload = {
                    checkInDate: document.getElementById('book-checkin').value,
                    checkOutDate: document.getElementById('book-checkout').value,
                    guestCount: parseInt(document.getElementById('book-guests').value),
                    roomsBooked: parseInt(document.getElementById('book-rooms').value),
                    userId: currentUser.id,
                    hotelId: parseInt(hotelId)
                };

                try {
                    const bRes = await fetch(`${BASE_URL}/bookings`, {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/json',
                            'Authorization': `Bearer ${jwtToken}`
                        },
                        body: JSON.stringify(bookingPayload)
                    });

                    if (!bRes.ok) {
                        const bErr = await bRes.json().catch(() => ({}));
                        throw new Error(bErr.message || 'Room reservation failed.');
                    }

                    alert('🎉 Reservation Confirmed! You can manage your trips under "My Bookings".');
                    hotelModal.style.display = 'none';
                    navMyBookings.click();
                } catch (err) {
                    alert(err.message);
                }
            });

        } catch (err) {
            modalBody.innerHTML = `<p style="color: red;">Failed to load hotel details.</p>`;
        }
    }

    // API: Fetch User's Bookings
    async function loadUserBookings() {
        if (!currentUser) return;
        bookingsList.innerHTML = `<div class="loading-state"><div class="spinner"></div><p>Fetching your hotel reservations...</p></div>`;

        try {
            const res = await fetch(`${BASE_URL}/users/${currentUser.id}/bookings`, {
                headers: { 'Authorization': `Bearer ${jwtToken}` }
            });

            if (!res.ok) throw new Error('Could not fetch user bookings');
            const bookings = await res.json();

            if (bookings.length === 0) {
                bookingsList.innerHTML = `<div class="loading-state"><h3>No active bookings found</h3><p>Explore hotels and book your next dream vacation on SaFar!</p></div>`;
                return;
            }

            bookingsList.innerHTML = bookings.map(b => `
                <div class="booking-card">
                    <div class="booking-info">
                        <h3>Hotel Booking #${b.id}</h3>
                        <div class="booking-dates">📅 Check-in: <strong>${b.checkInDate}</strong> → Check-out: <strong>${b.checkOutDate}</strong></div>
                        <div style="font-size: 0.85rem; color: var(--text-muted); margin-top: 0.2rem;">Guests: ${b.guestCount} | Rooms: ${b.roomsBooked || 1}</div>
                        <div class="booking-price">$${(b.totalAmount || b.totalPrice || 250.00).toFixed(2)}</div>
                    </div>
                    <div>
                        <button type="button" class="btn btn-sm btn-outline-danger btn-cancel-booking" data-id="${b.id}">Cancel Reservation</button>
                    </div>
                </div>`).join('');

            document.querySelectorAll('.btn-cancel-booking').forEach(btn => {
                btn.addEventListener('click', async () => {
                    const bId = btn.getAttribute('data-id');
                    if (confirm('Are you sure you want to cancel this booking?')) {
                        try {
                            const delRes = await fetch(`${BASE_URL}/bookings/${bId}`, {
                                method: 'DELETE',
                                headers: { 'Authorization': `Bearer ${jwtToken}` }
                            });
                            if (!delRes.ok) throw new Error('Failed to cancel booking');
                            alert('Booking canceled successfully.');
                            loadUserBookings();
                        } catch (err) {
                            alert(err.message);
                        }
                    }
                });
            });

        } catch (err) {
            bookingsList.innerHTML = `<div class="loading-state"><p style="color: red;">${err.message}</p></div>`;
        }
    }

    // Admin: Load Users List
    async function loadUsersAdminList() {
        usersAdminList.innerHTML = `<div class="loading-state"><div class="spinner"></div><p>Loading users...</p></div>`;
        try {
            const res = await fetch(`${BASE_URL}/users`, {
                headers: { 'Authorization': `Bearer ${jwtToken}` }
            });
            if (!res.ok) throw new Error('Failed to load user list. Admin access required.');
            const users = await res.json();

            usersAdminList.innerHTML = `
                <table style="width: 100%; border-collapse: collapse; font-size: 0.85rem;">
                    <thead>
                        <tr style="border-bottom: 2px solid var(--border-color); text-align: left;">
                            <th style="padding: 0.5rem;">ID</th>
                            <th style="padding: 0.5rem;">Name</th>
                            <th style="padding: 0.5rem;">Email</th>
                            <th style="padding: 0.5rem;">Role</th>
                            <th style="padding: 0.5rem;">Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        ${users.map(u => `
                            <tr style="border-bottom: 1px solid var(--border-color);">
                                <td style="padding: 0.5rem;">${u.id}</td>
                                <td style="padding: 0.5rem;">${escapeHtml(u.firstName)} ${escapeHtml(u.lastName)}</td>
                                <td style="padding: 0.5rem;">${escapeHtml(u.email)}</td>
                                <td style="padding: 0.5rem;"><strong>${u.role || 'USER'}</strong></td>
                                <td style="padding: 0.5rem;">
                                    <button class="btn btn-sm btn-outline-light btn-promote-user" data-id="${u.id}" style="color: var(--agoda-blue); border-color: var(--agoda-blue);">Promote Owner</button>
                                </td>
                            </tr>`).join('')}
                    </tbody>
                </table>`;

            document.querySelectorAll('.btn-promote-user').forEach(b => {
                b.addEventListener('click', async () => {
                    const uId = b.getAttribute('data-id');
                    try {
                        const pRes = await fetch(`${BASE_URL}/users/${uId}/promote-owner`, {
                            method: 'PATCH',
                            headers: { 'Authorization': `Bearer ${jwtToken}` }
                        });
                        if (!pRes.ok) throw new Error('Promotion failed.');
                        alert('User promoted to Owner successfully!');
                        loadUsersAdminList();
                    } catch (err) {
                        alert(err.message);
                    }
                });
            });

        } catch (err) {
            usersAdminList.innerHTML = `<p style="color: red; padding: 1rem;">${err.message}</p>`;
        }
    }

    // Helper Utility: Escape HTML
    function escapeHtml(str) {
        if (!str) return '';
        return String(str).replace(/[&<>"']/g, function (m) {
            return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#039;' }[m];
        });
    }

    // Helper: JWT Payload Decode
    function extractUserIdFromToken(token) {
        try {
            const base64Url = token.split('.')[1];
            const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
            const jsonPayload = decodeURIComponent(atob(base64).split('').map(c => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2)).join(''));
            const decoded = JSON.parse(jsonPayload);
            return decoded.userId || decoded.id || decoded.sub || 1;
        } catch (e) {
            return 1;
        }
    }
});
