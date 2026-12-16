# Patient Admission Management App

## Backend (Java 26, Spring Boot 4.1.0, PostgreSQL)
1. PostgreSQL database `Book` on port 5432, user `postgres`, password `root` (or configure `DATABASE_URL`, `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`).
2. Eclipse: File > Import > Maven > Existing Maven Projects > select `backend`.
3. Maven > Update Project, then run `PatientApplication` as Java Application (port 8080).

## Frontend (React + Vite, needs Node.js 20+)
    cd frontend
    npm install
    npm run dev
Open http://localhost:5173

## Cloud Deployment

### Option 1: Easiest 1-Click Full-Stack Deploy (Render Blueprint)
This repository includes a [`render.yaml`](./render.yaml) Blueprint that provisions PostgreSQL, the Spring Boot Docker backend, and the React/Vite frontend together:
1. Sign in to [Render](https://dashboard.render.com) and click **New > Blueprint**.
2. Select the `Laxman0305/Patient-Management-System` repository and click **Apply**.
3. Once deployed, optionally tighten `CORS_ALLOWED_ORIGINS` on `patient-backend` from `https://*.onrender.com` to your exact frontend URL.

### Option 2: Vercel (Frontend) + Railway / Render / Aiven (Backend & PostgreSQL)
1. Deploy a PostgreSQL database and the `backend` service (using `backend/Dockerfile`):
   - Set `DATABASE_URL` (supports `postgres://...`, `postgresql://...`, or `jdbc:postgresql://...`).
   - Set `CORS_ALLOWED_ORIGINS` to your Vercel URL (e.g. `https://your-app.vercel.app`).
2. Import the repo in [Vercel](https://vercel.com) with **Root Directory** set to `frontend`:
   - Set environment variable `VITE_API_URL` to your deployed backend URL (e.g. `https://your-backend.up.railway.app`).
   - Deploy.

## API
GET /patients?name=&ward=&department=&doctor=
POST /patients, PUT /patients/{id}, PATCH /patients/{id}/discharge, DELETE /patients/{id}
