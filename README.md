# Kodi za Nyumba

This repository contains the static dashboard prototype and a Spring Boot SMS reminder backend. The backend stores tenants in a local H2 database and sends SMS to both tenant and landlord two days before the recorded payment date.

## Deployment overview

Deploy the backend as a Docker web service and deploy `dashboard.html` plus its referenced assets (`styles.css`, `app.js`) as a static site. The static dashboard must be configured to call the public HTTPS URL assigned to the backend. Replace `window.KODI_API_BASE` in `dashboard.html` with that backend URL before deploying (for example, `https://your-api.example.com`). The default `localhost:8080` is for local development only.

For a beginner-friendly host such as Render:

1. Push this repository to a private GitHub repository.
2. Create a Render **Web Service** from that repository and select Docker. Add `BEEM_API_KEY`, `BEEM_SECRET_KEY`, `BEEM_SENDER_NAME` and `BEEM_ENABLED=true` as runtime environment variables in the service settings. Do not add them to the Dockerfile or Git.
3. Attach persistent storage for the backend at `/app/data` (the H2 file database lives there) so tenant records survive restarts and deployments. Keep the backend service online for its scheduled job to run.
4. Copy the backend's HTTPS service URL. Set `window.KODI_API_BASE` in the dashboard to that URL, then create a Render Static Site for this repo with publish directory `.`. If there are deployment build quirks with repository root, use a separate frontend directory in a later cleanup.
5. Confirm the API is reachable from the public dashboard, add a test tenant with a payment date at least two days ahead, and verify Beem delivery using an authorized test phone.

The current broad CORS setting is suitable for early testing only; before production, restrict it to the exact dashboard domain.

## Requirements

- Java 17+
- Maven 3.9+
- Beem SMS API credentials and an approved sender name

## Run

Set these environment variables in the backend environment (never put credentials in browser JavaScript or commit them):

```sh
export BEEM_API_KEY='your-api-key'
export BEEM_SECRET_KEY='your-secret-key'
export BEEM_SENDER_NAME='YourApprovedSender'
```

Then start the service:

```sh
mvn spring-boot:run
```

The scheduler runs daily at 09:00 in `Africa/Dar_es_Salaam`. Configure `REMINDER_CRON` and `REMINDER_ZONE` to change this. Set `BEEM_ENABLED=false` to disable outbound messages while developing. Database files are kept under `./data`.

## API

Create a tenant (dates use ISO format, `YYYY-MM-DD`):

```http
POST /api/tenants
Content-Type: application/json

{
  "name": "Asha Juma",
  "phone": "255712345678",
  "landlordName": "Onesmo Mollel",
  "landlordPhone": "255754321098",
  "houseName": "Nyumba ya Msasani",
  "room": 4,
  "rent": 300000,
  "paymentPeriodMonths": 3,
  "nextPaymentDate": "2027-01-15"
}
```

- `GET /api/tenants` lists stored tenants.
- `PUT /api/tenants/{id}/payment-date` with `{"nextPaymentDate":"2027-04-15"}` records the next due date after payment.
- `POST /api/tenants/{id}/payment-received` advances the due date by that tenant's saved payment period.
- `DELETE /api/tenants/{id}` deletes the tenant.

Houses are still stored in browser `localStorage`; tenant records are loaded from and saved to the backend. The dashboard needs the backend running on `http://localhost:8080`. Beem credentials stay on the server and are never exposed in the page.
