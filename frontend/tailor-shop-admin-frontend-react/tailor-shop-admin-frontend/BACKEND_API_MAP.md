# Backend integration map

This document records the routes verified against the Spring Boot source archive supplied with this project. API calls use the backend's actual DTO names and HTTP methods.

## Authentication

| Method | Route | Request |
| --- | --- | --- |
| POST | `/api/v1/auth/register` | `RegisterRequest`: user code, username, password, full name, gender, phone, email, address |
| POST | `/api/v1/auth/login` | `{ username, password }` |
| POST | `/api/v1/auth/refresh?refreshToken=...` | Refresh token query parameter |
| POST | `/api/v1/auth/logout` | Bearer access token in `Authorization` header |

The backend returns an `AuthResponse` directly (not wrapped in `ApiResponse`): `accessToken`, `refreshToken`, `username`, `fullName`, `role`, `userId`.

## Data modules

| Module | Base route | Supported operations |
| --- | --- | --- |
| Customers | `/api/v1/customers` | GET list / GET by ID / POST / PUT by ID / DELETE by ID |
| Products | `/api/v1/products` | GET list / GET by ID / POST / PUT by ID / DELETE by ID |
| Categories | `/api/v1/categories` | GET list / GET by ID / POST / PUT by ID / DELETE by ID |
| Brands | `/api/v1/brands` | GET list / GET by ID / POST / PUT by ID / DELETE by ID |
| Fabrics | `/api/v1/fabrics` | GET list / GET by ID / POST / PUT by ID / DELETE by ID |
| Suppliers | `/api/v1/suppliers` | GET list / GET by ID / POST / PUT by ID / DELETE by ID |
| Expenses | `/api/v1/expenses` | GET list / GET by ID / POST / PUT by ID / DELETE by ID |
| Payments | `/api/v1/payments` | GET list / GET by ID / POST / PUT by ID |
| Purchases | `/api/v1/purchases` | GET list / GET by ID / POST / PUT by ID / PATCH `/{id}/receive` |
| Sales | `/api/v1/sales` | GET list / GET by ID / POST / PUT by ID / PATCH `/{id}/cancel` |
| Users | `/api/v1/users` | GET list / GET by ID / POST / PUT by ID / DELETE by ID |
| Tailoring orders | `/api/v1/orders` | GET list / GET by ID / POST / PUT by ID / PATCH `/{id}/assign-tailor` / PATCH `/{id}/status` / POST `/{id}/payment` |
| Measurements | `/api/v1/measurements` | POST / GET by ID / GET `/customer/{customerId}` |
| Dashboard | `/api/v1/dashboard` | GET dashboard summary |

## Special routes

Inventory is deliberately not under `/api/v1` in this backend:

| Method | Route | Request body |
| --- | --- | --- |
| POST | `/inventory/stock-in` | `StockInRequest`: `productId`, `quantity`, optional `referenceType`, `referenceId`, `note` |
| POST | `/inventory/stock-out` | `StockOutRequest`: `productId`, `quantity`, optional `referenceType`, `referenceId`, `note` |
| POST | `/inventory/adjust` | `StockAdjustmentRequest`: `productId`, `newQuantity`, `reason` |
| GET | `/inventory/product/{productId}` | No body |

Tailoring order actions:

- `PATCH /api/v1/orders/{id}/assign-tailor?tailorId={userId}`
- `PATCH /api/v1/orders/{id}/status` with `{ "newStatus": "...", "note": "..." }`
- `POST /api/v1/orders/{id}/payment` with a JSON number (a `BigDecimal`), not an object.

Report routes:

- `GET /api/v1/reports/sales?dateFrom=YYYY-MM-DD&dateTo=YYYY-MM-DD`
- `GET /api/v1/reports/revenue?dateFrom=...&dateTo=...`
- `GET /api/v1/reports/expenses?dateFrom=...&dateTo=...`
- `GET /api/v1/reports/profit?dateFrom=...&dateTo=...`
- `GET /api/v1/reports/tailoring?dateFrom=...&dateTo=...`
- `GET /api/v1/reports/inventory`

## Response and paging

Business controllers use `ApiResponse<T>` with `success`, `message`, `data`, and `timestamp`. List endpoints wrap a `PageResponse<T>` with `data`, `page`, `size`, `totalElements`, and `totalPages`. The frontend unwraps both levels and sends the backend's zero-based `page`, `size`, `keyword`, and `status` search parameters.

## Backend capabilities not exposed by the supplied controllers

- Audit logs only expose `POST /api/v1/audit-logs`; there is no read/list endpoint.
- Roles only expose `POST /api/v1/roles/init`; there is no role listing or role/permission assignment API.
- Users can be created and updated, but the supplied user DTOs do not accept a role list.
- Measurements have no all-records list endpoint; the frontend reads them per customer.
- Purchase endpoints manage the purchase header and receive action; there is no purchase-item controller in the supplied archive.

The frontend does not pretend these unsupported operations exist.
