# Integration verification notes

## Source review completed

The following mappings were checked against the Java controller and DTO source in the supplied backend ZIP:

- CRUD field names and configured update field names: customers, products, categories, brands, fabrics, suppliers, expenses, payments, purchases, users.
- Tailoring order create/update fields: `TailoringOrderCreateDto` and `TailoringOrderUpdateDto`.
- POS sale request fields: `SaleCreateDto` and `SaleItemCreateDto`.
- Measurement form fields: all 18 numeric measurement properties in `MeasurementCreateDto`.
- Page wrapper: `ApiResponse<T>` + `PageResponse<T>`.
- Special paths and verbs: `/inventory/...`, order tailor/status/payment actions, purchase receive, sale cancel, and report date query parameters.

## Corrections in this version

1. Required DTO values are now marked required/defaulted in product, fabric, purchase, order, customer and user forms where appropriate.
2. Edit forms hide values that the corresponding update DTO does not accept (purchase supplier/date, payment reference fields and order customer).
3. Product category and brand columns resolve IDs to names using the backend lookup endpoints.
4. Measurement entry and history show all 18 DTO measurement properties.
5. Tailor assignment loads users from `/api/v1/users` and prioritizes users with a `TAILOR` role; manual ID is only a fallback when users cannot be loaded.
6. Order payments call `POST /api/v1/orders/{id}/payment` with a JSON number, matching the controller's `@RequestBody BigDecimal`.
7. Dashboard weekday text is generated from the current date instead of being hardcoded.

## Not verifiable from source-only review

A complete live integration test requires the Spring Boot app, its configured database, and a valid user account to be running. The project source was syntax-checked, but package installation timed out in the build environment, so a Vite production build and browser/API end-to-end test were not completed here.
