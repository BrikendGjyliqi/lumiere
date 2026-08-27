# LUMIÈRE

A full-stack platform for an optical store: a customer-facing website, an admin panel with
point-of-sale and inventory management, and a Spring Boot API behind both.

## Structure

This is a monorepo with three parts:

- **`/` (root)** — the customer website. Vue 3 + Vite. Product catalog, cart, checkout,
  order history, wishlist, profile, appointments, prescriptions, and a public lens catalog.
- **`admin/`** — the admin panel. Vue 3 + Vite. Products, inventory, orders, customers,
  point-of-sale (POS), appointments, prescriptions, optical orders (frame + lens fitting),
  and a lens catalog manager.
- **`backend/`** — the API. Spring Boot 3.4 (Java 21), PostgreSQL, JWT-based auth. Serves
  both frontends above.

## Tech stack

- **Frontend (website + admin):** Vue 3, Vite, Vue Router, Pinia, Tailwind CSS, Axios
- **Backend:** Spring Boot 3.4, Spring Security (JWT), Spring Data JPA, PostgreSQL, Flyway
- **Local infra:** Docker Compose (PostgreSQL)

## Running locally

You'll need Node.js, Java 21, and Docker.

**1. Database**

```bash
cd backend
docker compose up -d
```

**2. Backend API** (port 8080)

```bash
cd backend
./mvnw spring-boot:run
```

**3. Customer website** (port 5173)

```bash
npm install
npm run dev
```

**4. Admin panel** (port 5174, separate terminal)

```bash
cd admin
npm install
npm run dev
```

## Environment variables

Both frontends read `VITE_API_BASE` (see `.env.example` in each — copy to `.env` and adjust
if the API isn't on `http://localhost:8080/api`).

The backend works out of the box with local dev defaults for the database and JWT signing
keys (see `backend/src/main/resources/application.yml`). For anything beyond local
development, override these via environment variables instead of editing the file:

| Variable | Purpose | Local default |
|---|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | PostgreSQL connection | `lumiere` / `lumiere` on `localhost:5432` |
| `JWT_ACCESS_SECRET`, `JWT_REFRESH_SECRET` | JWT signing keys | dev-only placeholder keys, not production secrets |

## Default admin login (local dev only)

Seeded by the first database migration — **not real credentials for any live system**:

```
admin@lumiere.test / Admin123!
```

## Status

**Built:** product catalog & search, cart & checkout, order management, customer accounts,
wishlist, admin panel, POS, inventory tracking with audit history, appointments,
prescriptions, optical orders (frame + lens + coating fitting), lens catalog with images.

**Not built (yet):** multi-branch/multi-location support, lab order integration,
supplier/purchase-order management, fiscal invoicing.
