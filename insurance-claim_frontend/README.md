# ClaimGuard Frontend

React (JavaScript) + Vite + React Router + Tailwind + Recharts + Axios.

## Run

```bash
cd frontend
npm install
npm run dev
```

Opens http://localhost:5173.

## Demo accounts (password `demo123`)

| Role                | Email                |
| ------------------- | -------------------- |
| Customer            | customer@demo.com    |
| Claims Officer      | officer@demo.com     |
| Fraud Investigator  | fraud@demo.com       |
| Senior Manager      | manager@demo.com     |
| Admin               | admin@demo.com       |

## Modules covered

1. Auth — login, register, JWT-style session, role-based protected routes
2. Policies — list, search, details, history
3. Claims — submit, list, filter, paginate, detail view
4. Documents — upload, list, delete, validate file type
5. Verification — runs on submit (policy/coverage/duplicate checks)
6. **Fraud Detection** — `mockFraudPredict` mirrors the Python ML service
   contract `{ fraudScore, riskLevel }`. Risk bands: 0–30 LOW, 31–70
   MEDIUM, 71–100 HIGH. Stored on every claim.
7. Approval Workflow — auto-approve <₹50K, officer review ₹50K–₹5L,
   senior manager >₹5L, HIGH risk routed to fraud queue.
8. Customer Portal — dashboard cards for active/submitted/approved/pending/rejected.
9. Analytics — line, bar, area, pie charts.
10. Admin — users, roles, audit logs.

## Connecting to Spring Boot

Set `VITE_API_URL` in `.env` and replace mock function bodies in
`src/api/client.js` with real `http.get/post` calls. The axios instance
is already exported as `http`.