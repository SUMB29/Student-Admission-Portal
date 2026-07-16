# Stream Allocation Backend (Spring Boot + MongoDB)

Implements the form-submission → stream-cascade → recheck → management-quota
workflow. Run with `mvn spring-boot:run` (requires a local/remote MongoDB —
edit `spring.data.mongodb.uri` in `application.properties`).

## Collections

| Collection          | Java class             | Purpose                                             |
|---------------------|-------------------------|------------------------------------------------------|
| `users`              | `Student`               | Master table — every submitted student, always written |
| `cs_students`        | `CsStudent`              | Students allocated to CS                              |
| `bioscience_students`| `BioScienceStudent`      | Students allocated to Bio Science                     |
| `commerce_students`  | `CommerceStudent`        | Students allocated to Commerce                        |
| `arts_students`      | `ArtsStudent`            | Students allocated to Arts                            |
| `management_quota`   | `ManagementQuotaStudent` | Students not eligible for any stream by marks alone   |
| `recheck_requests`   | `RecheckStudent`         | Extra copy created only when the "Recheck" box is ticked |

Every stream/recheck/management document stores `originalStudentId`, the
`_id` of its matching row in `users`, so records can be cross-referenced and
kept in sync.

## Subject marks & percentage (board-aware)

| Board | Subjects to enter | Percentage formula |
|---|---|---|
| WBBSE | 7 | sum of all 7 / 7 |
| CBSE | 6 | sum of **best 5 of the 6** / 5 |
| ICSE | 6 | sum of **best 5 of the 6** / 5 |

`subjectMarks` is a plain list (`List<Integer>`, each 0-100) - the backend
validates the count against the board (7 for WBBSE, 6 for CBSE/ICSE) and
rejects the request with a 400 if it doesn't match. For CBSE/ICSE the
response/stored record also carries `bestFiveTotal` (the 5 marks actually
used) alongside `totalMarks` (sum of all 6 entered, kept for reference).

## Paid stream upgrade via Management Quota

A student who ends up going through Management Quota (either because they
declined every stream they were offered, or because their percentage was
≤60%) may request one of the streams ranked ABOVE their natural eligibility
instead, for a fee:

| Requested stream | Fee |
|---|---|
| CS | ₹90,000 |
| Bio Science | ₹75,000 |
| Commerce | ₹50,000 |
| Arts | ₹25,000 |

Which streams count as "upper" depends on what the student was naturally
eligible for by marks:

| Naturally eligible for | Upper-stream options offered |
|---|---|
| CS | none (already the top stream) |
| Bio Science | CS |
| Commerce | CS, Bio Science |
| Arts | CS, Bio Science, Commerce |
| Nothing (≤60%) | CS, Bio Science, Commerce, Arts |

`GET /api/students/eligibility` returns this list as
`managementQuotaUpperStreamOptions`, plus the full fee table as
`upgradeFees`, so the frontend can present the choice and the fee before
the student submits. On submit, `requestedUpgradeStream` (optional) is
validated server-side against the same rule (never trusting a client-sent
fee), and the resulting fee is stored on the `management_quota` record
(`requestedUpgradeStream`, `upgradeFee`) for the admin to see before
approving.

## Cascade rule (percentage bands)

| Percentage | Primary stream | Offered instead if declined |
|---|---|---|
| > 90 | CS | Bio Science / Commerce / Arts (pick one - no Management Quota here, nothing to upgrade into) |
| > 80 | Bio Science | Commerce / Arts / **Management Quota** (pick one) |
| > 70 | Commerce | Arts / **Management Quota** (pick one) |
| > 60 | Arts | Management Quota |
| ≤ 60 | — (none) | Management Quota (forced, no choice) |

Management Quota is available as an opt-out at every band except the top
one (CS) - a student already eligible for CS has nowhere "up" to request
via Management Quota, so it isn't offered there. Everywhere else, a
student who doesn't want any of the streams they're offered can still
choose Management Quota instead of being forced into a lower stream.

The backend re-validates `chosenStream` server-side against this table on
submit — the frontend cascade UI is for UX only, not the source of truth.

## API

### `POST /api/students/eligibility`
Call as soon as DOB + all 5 marks are filled in, to drive the cascading
"do you want X?" questions before the user hits Submit.

Request (WBBSE - 7 marks):
```json
{ "board": "WBBSE", "dateOfBirth": "2008-05-12", "subjectMarks": [95, 92, 90, 88, 91, 85, 89] }
```
Request (CBSE/ICSE - 6 marks, best 5 used):
```json
{ "board": "CBSE", "dateOfBirth": "2008-05-12", "subjectMarks": [95, 92, 90, 88, 91, 60] }
```
Response:
```json
{
  "age": 18, "totalMarks": 630, "bestFiveTotal": 456, "percentage": 91.2,
  "primaryStream": "CS",
  "fallbackOptions": ["BIOSCIENCE", "COMMERCE", "ARTS"],
  "allowedChoices": ["CS", "BIOSCIENCE", "COMMERCE", "ARTS"]
}
```
(`bestFiveTotal` is `null` for WBBSE - percentage there comes straight from `totalMarks / 7`.)

### `POST /api/students/submit`
The Submit button. Body = full form + the stream the student finally chose
(omit `chosenStream` if percentage ≤ 60) + the Recheck checkbox.
```json
{
  "name": "Aritra Das", "address": "Kolkata", "school": "ABC High School",
  "board": "WBBSE", "dateOfBirth": "2008-05-12",
  "subjectMarks": [95, 92, 90, 88, 91, 85, 89],
  "chosenStream": "CS",
  "recheck": true
}
```
Stores into `users` + `cs_students` (+ `recheck_requests` since `recheck: true`).

### `GET /api/students`
Read-only list of every student ever submitted (the master `users` table),
regardless of which stream/management-quota they ended up in. Powers a
"User Details" view on the frontend.

### `GET /api/streams/cs` / `/api/streams/bioscience` / `/api/streams/commerce` / `/api/streams/arts`
Read-only list of every student already allocated into that stream table.
Used to power a "view by stream" navbar on the frontend.

### `GET /api/recheck` / `GET /api/recheck/{id}`
List / view pending recheck requests.

### `PUT /api/recheck/{id}`
Admin corrects marks/details. Recalculates age & percentage, updates the
recheck doc (`status → REVIEWED`), and propagates the correction into
`users` and into whichever stream/management-quota table the student
currently sits in.

### `GET /api/management-quota` / `GET /api/management-quota/{id}`
List / **See** button — view a management-quota applicant's full details.

### `POST /api/management-quota/{id}/approve`
**Approve** button. Body:
```json
{ "stream": "COMMERCE" }
```
Copies the student into the chosen stream table, updates `users`, deletes
the row from `management_quota`, and also deletes it from
`recheck_requests` if a pending recheck existed for the same student.

## Notes / assumptions
- Each subject mark is assumed out of 100.
- Subject count and percentage formula depend on board - see table above.
  Sending the wrong number of marks for a board returns a 400.
- Age is computed server-side from `dateOfBirth` via `java.time.Period`.
- CORS is pre-configured for `http://localhost:3000` (default Next.js dev
  origin) in `config/CorsConfig.java` — adjust for your deployment.
