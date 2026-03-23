# Profile Management – Acceptance Criteria (Mom & Doctor)

## Scope
- Feature: Profile viewing and editing for Moms and Doctors.
- Platforms: Android (Compose) and iOS (SwiftUI) with shared KMP ViewModels.
- Backend: Use the Postman collection in this repo at `postman_collection.json` (Kong Gateway http://localhost:8000) as the source of truth for endpoints, fields, and validation.
- Auth: All profile operations require a valid Bearer token; token refresh and 401 handling follow the global authentication system.

## Source of Truth
- Postman collection: `postman_collection.json` at the repo root (microservices via Kong Gateway).
- Endpoints (per Postman):
  - Mom
    - GET profile: GET /api/moms/profile
    - Update profile (JSON-only): PUT /api/moms/profile (application/json)
    - Update profile (multipart): PUT /api/moms/profile (multipart/form-data)
    - Check authorization: GET /api/moms/check-authorization
  - Doctor
    - GET profile: GET /api/doctors/profile
    - Update profile (JSON-only): PUT /api/doctors/profile (application/json)
    - Update profile (multipart): PUT /api/doctors/profile (multipart/form-data)
    - Check authorization: GET /api/doctors/check-authorization

## Critical Rules
- Dual-path update for both Mom and Doctor:
  - JSON-only request when profile image is not changed.
  - Multipart request when profile image is changed.
- Field names and enums must match the Postman collection exactly.
- Authentication header: `Authorization: Bearer <token>` on all requests.
- Handle 401/403 consistently with global auth flows.
- Follow zero-tolerance standards: no comments in production code; no unused imports; Result<T> error flow; logging only from ViewModels.

## Data Contracts (from Postman)
- Mom update fields:
  - JSON body: { fullName?, phone?, maritalStatus? }
  - maritalStatus enum: SINGLE, MARRIED, DIVORCED, WIDOWED
- Doctor update fields:
  - JSON body: { name?, phone?, specialization? }
  - specialization enum: GENERAL_MEDICINE, PEDIATRICS, GYNECOLOGY, CARDIOLOGY, ORTHOPEDICS
- Multipart shape (Mom & Doctor when photo changes):
  - Part `data`: JSON string with the same optional fields as above
  - Part `photo`: binary file (image/*)
  - All fields optional in `data` for partial updates (server validates)
- Response semantics: Base wrapper with `success`, `data` or `message` as per Postman; map via ResponseModel → DomainModel → UiModel.

## Client Behavior – Acceptance Criteria
1. View current profile
   - On screen open, fetch profile via GET endpoint.
   - Display name, email (read-only), phone, and type-specific fields.
   - Display current photo if `photoUrl`/`photo` present; fallback to initials otherwise.
2. Edit mode
   - Toggle edit mode to enable fields.
   - Optional image change via camera/gallery. If selected, set `isPhotoChanged = true` and show preview.
3. Submit update – JSON path
   - When `isPhotoChanged = false`, send PUT JSON with only modified fields.
   - Content-Type: application/json.
4. Submit update – multipart path
   - When `isPhotoChanged = true`, send PUT multipart.
   - Parts: `data` (JSON string of changed fields), `photo` (file). Use image/* mime; unique filename is fine.
   - Show upload progress indicator during request.
5. Validation
   - Client-side minimal checks for enums and basic phone format.
   - Surface server validation errors (`message`) in UI.
6. Error handling
   - Non-2xx → show error banner/snackbar/alert with server `message` or fallback.
   - 401 → follow AppStateManager flow. 403 → show forbidden state where applicable.
7. Success handling
   - Update UI state with returned `data`.
   - Exit edit mode, clear `isPhotoChanged`, refresh displayed photo.
8. Accessibility & UX
   - Disable submit while loading; progress visible; preserve state across navigation.

## Technical Implementation Requirements
- Architecture: MVI with UiState/Event/Effect; ViewModel owns orchestration.
- Data flow:
  - Repository selects JSON vs multipart based on ViewModel-provided flag.
  - HTTP: Ktor client with automatic Bearer injection; JSON & Multipart plugins via DI.
  - Repositories return `Result<T>`; exceptions bubble up; only ViewModels log.
- Multipart utilities: Reuse registration multipart pattern; align headers/parts; no inline comments (TODOs only if necessary).
- Models: ResponseModel → DomainModel → UiModel mapping; keep naming consistent and limit exposure of server-only fields.
- DI: Bind profile data sources to Ktor implementations.

## Definition of Done (DoD)
- Unit tests
  - Repository: success/failure for JSON and multipart updates; verify payload and headers.
  - Use cases: happy path + error propagation.
  - ViewModels: state transitions, edit toggle, photo change, effects.
- Integration checks
  - Smoke test JSON and multipart endpoints on dev server for Mom & Doctor.
- UI checks
  - Image preview, upload progress, disabled submit during loading, error display, state reset on success.
- Compliance
  - Matches Postman contract (paths, fields, enums, methods, content types, auth header).
  - Zero-tolerance standards satisfied; DI and MVI patterns respected.

## Notes
- JSON-only path when the photo is not changed.
- Multipart path when the photo is changed; `data` JSON + `photo` file.
- Always verify endpoints and fields from the Postman collection during development.
