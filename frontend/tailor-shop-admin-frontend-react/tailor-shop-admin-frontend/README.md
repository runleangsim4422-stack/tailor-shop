# Tailor Studio — React Admin Frontend

A responsive React admin workspace designed around the uploaded **Tailor Shop Spring Boot backend**. It uses the backend's JWT authentication, `/api/v1` endpoints, DTO field names, paged list response and status workflows.

## Requirements

- Node.js 18.18+ (Node 20+ recommended)
- npm 9+
- The Tailor Shop Spring Boot backend running on `http://localhost:8080`

## Run locally

1. Unzip this project.
2. Open a terminal inside `tailor-shop-admin-frontend`.
3. Install packages:

   ```bash
   npm install
   ```

4. Start the React development server:

   ```bash
   npm run dev
   # or: npm start
   ```

5. Open `http://localhost:4200` in your browser and sign in using an account already created in the backend.

The Vite server proxies `/api`, `/inventory` and `/actuator` to `http://localhost:8080`. The development server uses port **4200** because the backend CORS configuration already allows localhost/127.0.0.1 and LAN clients on that port.

## Backend connection

By default, API requests use the same origin and Vite proxy. To connect to a different backend in a deployed environment, create `.env` based on `.env.example` and set:

```env
VITE_API_BASE_URL=http://localhost:8080
```

For a deployed frontend, add its exact origin to both CORS configurations in the backend (`SecurityConfig` and `WebConfig`) before connecting from a browser.

## Implemented modules

| Frontend area | Backend integration |
| --- | --- |
| Dashboard | `GET /api/v1/dashboard` |
| Customers | Customer list, create, update and delete |
| Products | Product list, create, update and delete |
| Categories & Brands | CRUD endpoints |
| Tailoring orders | List/create/update, status changes, tailor assignment and order payments |
| Measurements | Create and view all 18 backend measurement values by customer |
| Fabrics & Suppliers | CRUD endpoints |
| Stock control | `/inventory/stock-in`, `/inventory/stock-out`, `/inventory/adjust`, `/inventory/product/{productId}` |
| Point of sale | `POST /api/v1/sales` with sale items and calculated totals |
| Sales history | List, update and cancel sales |
| Purchases | List, create, update and receive purchase records |
| Payments | List, create and update payments |
| Expenses | CRUD endpoints |
| Team members | User list, create, update and delete |
| Reports | Sales, revenue, expenses, profit, tailoring and inventory reports |

## Authentication

- Login sends `{ "username": "...", "password": "..." }` to `POST /api/v1/auth/login`.
- Access and refresh tokens are stored in browser local storage.
- The API client sends `Authorization: Bearer <accessToken>` on authenticated requests.
- A `401` response triggers one refresh attempt using `POST /api/v1/auth/refresh?refreshToken=...`.
- Sign out calls `POST /api/v1/auth/logout` and clears the local session.

## Notes about the supplied backend

The UI intentionally follows the backend source rather than assuming conventional paths. See [`BACKEND_API_MAP.md`](./BACKEND_API_MAP.md) for the verified route and DTO map:

- Inventory is mapped to `/inventory/...`, not `/api/v1/inventory/...`.
- List endpoints return `ApiResponse<PageResponse<T>>`; list rendering unwraps both envelope and page data.
- The backend has no read/list endpoint for audit logs, no role/permission management read endpoint, and no user-role assignment endpoint in the supplied controllers/DTOs. Those controls are not fabricated in this frontend.
- The supplied purchase controller accepts purchase totals and supplier information, but does not expose a purchase-item controller. The purchase screen therefore manages the purchase record and its receive action, not individual purchase line items. The create form sends all fields required by `PurchaseCreateDto`; edit mode only displays fields accepted by `PurchaseUpdateDto`.
- Measurements are loaded through `/api/v1/measurements/customer/{customerId}` because the backend does not expose a general measurements list endpoint.
- Tailor assignment accepts a `tailorId` query parameter. The screen loads staff through `/api/v1/users`, prioritizes users with a `TAILOR` role, and only falls back to manual ID entry if staff cannot be loaded.

## Build

```bash
npm run build
npm run preview
```

The project uses React 18, Vite 6, React Router 6, Axios and Lucide icons. No backend source files are changed by this frontend project. The front-end JSX/JavaScript syntax was checked, but the production Vite build still needs to be run on your computer after `npm install`.
