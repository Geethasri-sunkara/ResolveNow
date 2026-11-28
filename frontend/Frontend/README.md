# ResolveNow Frontend

A simple HTML/CSS/JavaScript frontend for the ResolveNow Spring Boot microservices project.

## Files
- `index.html` — login/register and dashboard
- `style.css` — responsive styling
- `app.js` — calls the API Gateway at `http://localhost:8080`

## Run
1. Start Eureka, Auth Service, Complaint Service, Assignment Service, Notification Service, and API Gateway in Eclipse.
2. Open `index.html` in a browser, or use VS Code Live Server.
3. Register a user if needed, then log in.
4. Raise a complaint, refresh the dashboard, and inspect status, assignment, and notification.

## Important integration notes
- The frontend currently sends `userId: 1` when creating a complaint because the current backend login response does not expose a numeric user ID and the JWT currently contains the username. Before final review, update backend logic so the authenticated username maps to the actual user ID. Do not assume the UI's `userId: 1` is secure.
- If browser requests fail with a CORS error, configure CORS at API Gateway for the frontend origin (for example `http://127.0.0.1:5500` if using Live Server) and allow `GET, POST, PUT, DELETE, OPTIONS` plus `Authorization` and `Content-Type` headers.
- The frontend includes create/read/status-update UI. DELETE operations and load-balancing demo still need backend implementation/configuration and testing to meet the rubric fully.
- For login, the API Gateway must permit `/auth/login` and `/auth/register`; all other routes require a valid JWT as configured in the current gateway filter.
