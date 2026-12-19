# StepUp Foundation Website (Angular + Spring Boot)

This project includes:
- `frontend/` - Angular website for Step Up Foundation
- `backend/` - Spring Boot REST API serving NGO content and contact form handling

## NGO Content Seeded Into the Site

The site is prefilled with public details gathered from the links you shared:
- Facebook: `https://www.facebook.com/stepupfoundation2010/`
- Instagram: `https://www.instagram.com/step.up_foundation/`

Included content:
- Pune location and NGO focus
- mission centered on adolescent emotional and physical health
- phone and email
- social links
- sample program cards and highlights

## Run Backend

Start PostgreSQL first. Copy `.env.example` to `.env`, replace both password
placeholders, then load the values into your shell:

```powershell
Copy-Item .env.example .env
$env:DB_PASSWORD = "your-database-password"
$env:DB_USERNAME = "stepup"
$env:ADMIN_INITIAL_USERNAME = "gaurivaid"
$env:ADMIN_INITIAL_PASSWORD = "your-initial-admin-password"
docker compose up -d postgres
```

The initial admin account is created only when the `admin_user` table is empty.
Passwords are stored as BCrypt hashes. Keep `.env` out of source control and use
managed secrets in deployed environments.

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Backend runs on `http://localhost:8080`.

API endpoints:
- `GET /api/health`
- `GET /api/site-content`
- `GET /api/profile`
- `GET /api/programs`
- `GET /api/highlights`
- `POST /api/contact`

## Run Frontend

```powershell
cd frontend
npm install
npm start
```

Frontend runs on `http://localhost:4200`.

The development server proxies `/api` to `http://localhost:8080`.

## Admin Content Management

Open `http://localhost:4200/admin` and sign in with the initial admin account.
The editor manages:

- organization profile, contact details, impact statistics, and focus areas
- programs
- highlights
- Facebook and Instagram content

Each Add button scrolls to and focuses a field in the new entry. Entries remain
unsaved until you select **Save all changes**.

Admin authentication uses a server-side session with an HTTP-only cookie. Content
updates require both an authenticated admin session and a valid CSRF token. Site
content is persisted in PostgreSQL and changes are immediately returned by the
public content APIs.

The Angular app sends the `XSRF-TOKEN` cookie as the `X-XSRF-TOKEN` header.
The backend accepts this raw header token while retaining masked tokens for form
parameters, and issues a fresh cookie on the next GET after login. A login response
of 403 ("The request was denied") indicates a CSRF failure; incorrect credentials
return 401 ("Invalid username or password").

## Notes

- The frontend includes a fallback content snapshot if backend is temporarily unavailable.
- Contact form submissions are accepted by backend and logged with a generated reference ID.
- If Maven fails with PKIX or certificate chain errors, import your organization certificate into the JDK truststore used by Maven, then rerun backend commands.
