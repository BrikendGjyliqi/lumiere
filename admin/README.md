# LUMIÈRE Admin

Vue 3 + Vite admin panel for managing the LUMIÈRE product catalog (brands, categories,
products). Shares the ink/gold/teal glass design language with the customer site, laid
out as a data-dense sidebar + table admin UI instead of a marketing page.

## Getting started

The backend (`../backend`) must be running first — see its README for setup
(`docker compose up -d` then `./mvnw spring-boot:run`, listening on `:8080`).

```bash
npm install
npm run dev
```

Vite is configured to run on port **5174** (the website dev server uses 5173, and the
backend's CORS config already allows both). Open the printed URL and sign in with the
seeded admin account:

| Email                | Password    |
|-----------------------|-------------|
| `admin@lumiere.test`  | `Admin123!` |

## Configuration

`.env` sets `VITE_API_BASE` (default `http://localhost:8080/api`) — point this at a
different backend if needed.

## What's here (Phase 2)

- JWT login backed by the real `/api/auth` endpoints, with silent access-token refresh
  on 401s (see `src/api/http.js` and `src/stores/auth.js`).
- Product, brand, and category management (`src/pages/products/`).
- Sidebar nav shows placeholders for Inventory / Orders / Customers / Appointments /
  POS — grayed out with a "Phase N" badge until those phases land.

Dashboard analytics, inventory movements, orders, and POS are out of scope for this
phase.
