# InsightFlowAI - SimplifIQ Intern Assessment Prototype

This project implements an end-to-end automated lead workflow:
1. Capture and validate lead form input.
2. Enrich company context using public data (Clearbit + website scraping fallback).
3. Generate a personalized PDF audit report.
4. Email the report to the submitted lead.
5. (Bonus) Optionally log to Google Sheets and hook Google Drive archiving.

## Tech Stack
- Java 17
- Spring Boot
- WebMVC + Validation
- WebClient for API calls
- Jsoup for website scraping
- OpenPDF for report generation
- JavaMailSender for email delivery

## API

`POST /api/leads/submit`

### Request body
```json
{
  "name": "Jane Doe",
  "email": "jane@acme.com",
  "companyName": "Acme Labs",
  "companyWebsite": "acme.com",
  "notes": "Interested in GTM optimization"
}
```

### Success response
```json
{
  "status": "success",
  "message": "Lead processed and report emailed",
  "reportPath": "reports/Acme_Labs_audit_20260516_180010.pdf"
}
```

## UI Demo

A minimal Thymeleaf form is available at:
- `GET /`

Form submit endpoint:
- `POST /submit-form`

This UI triggers the same backend workflow and shows success/failure plus the generated report path.

## Local Setup

1. Configure environment variables (minimum needed for actual email delivery):
   - `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM`
2. Optional enrichment API:
   - `CLEARBIT_API_KEY`
3. Optional bonus:
   - `ENABLE_SHEETS_LOGGING=true`
   - `GOOGLE_ACCESS_TOKEN`, `GOOGLE_SHEET_ID`
   - `ENABLE_DRIVE_ARCHIVING=true`
   - `GOOGLE_DRIVE_FOLDER_ID`

4. Run:
```bash
./mvnw spring-boot:run
```
On Windows:
```powershell
.\mvnw.cmd spring-boot:run
```

## Design Notes
- If Clearbit data is unavailable, the system scrapes website metadata and uses deterministic inference fallbacks.
- Failures in optional bonus integrations do not break the main flow.
- PDF is generated to local `reports/` for traceability.

## Project Structure
- `lead/` input models + workflow endpoint
- `enrichment/` company research logic + fallbacks
- `report/` PDF generator
- `notification/` email sender
- `integrations/` Google Sheets/Drive integration hooks
- `config/` app-level properties

## Limitations
- Google Drive upload is a stub hook in this prototype (Sheets append is implemented).
- Personalization quality is constrained by public data quality and API limits.
- This is synchronous request handling; queue-based async architecture is recommended for scale.
