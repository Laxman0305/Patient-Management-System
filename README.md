# Patient Admission Management App

## Backend (Java 26, Spring Boot 4.1.0, PostgreSQL)
1. PostgreSQL database `Book` on port 5432, user `postgres`, password `root`.
2. Eclipse: File > Import > Maven > Existing Maven Projects > select `backend`.
3. Maven > Update Project, then run `PatientApplication` as Java Application (port 8080).

## Frontend (React + Vite, needs Node.js 20+)
    cd frontend
    npm install
    npm run dev
Open http://localhost:5173

## API
GET /patients?name=&ward=&department=&doctor=
POST /patients, PUT /patients/{id}, PATCH /patients/{id}/discharge, DELETE /patients/{id}
