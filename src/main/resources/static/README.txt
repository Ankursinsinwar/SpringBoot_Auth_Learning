Copy src/main/resources/static/ into the same location in your existing Spring Boot project.
Run your existing Spring Boot app and open http://localhost:8080/
Your existing backend must expose POST /auth/signup, POST /auth/login (raw JWT text), and GET /admin/dashboard, /editor/dashboard, /client/dashboard (plain text).
JWT login response must include a role claim (ADMIN, EDITOR, CLIENT), as in the previous JwtService example.
Do not enable a global /dashboard API route: dashboard.html is a public static page, while dashboard data is protected by JWT.
Logout clears sessionStorage only. Existing tokens remain valid until expiry; use server-side revocation for stronger logout.
For a production application, consider HttpOnly secure cookies and CSRF protection instead of JavaScript-accessible token storage.
