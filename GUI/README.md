# Food Donation Platform (GUI)

From this folder, compile and run with JDK 17 or later on a computer with a graphical desktop.

```sh
javac *.java
java GUI
```

This version stores records in its own `data/` folder.

The application creates `data/` and sample records on its first run. Demo accounts:

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `Admin123!` |
| Donor | `donor` | `Donor123!` |
| Recipient | `recipient` | `Recipient123!` |
| Volunteer | `volunteer` | `Volunteer123!` |

Use the demo admin only for a local class demonstration; change its password before sharing the project or its data folder. Public registration does not offer an Admin role.

## Project files

- `GUI.java` — Swing entry point, sign-in, registration and role dashboards.
- `Platform.java` — shared validation, authentication, business rules, reports and file repository.
- `User.java` — base user abstraction and Donor, Recipient, Volunteer and Admin implementations.
- `FoodDonation.java`, `FoodRequest.java`, `Delivery.java` — persisted records.
- `data/*.txt` — local records for this version. Do not delete this folder if you need to retain records.

## Features and workflow

Donors post food with dates, amount, pickup location and instructions. Recipients browse eligible listings and send requests. A request starts as Pending and reserves no food until an Admin approves it. Approval checks current stock, reserves the quantity and creates a delivery assignment. An Admin assigns a Volunteer; that Volunteer can accept the assignment and move it through pickup, transit, delivered and completed. Donors and recipients can inspect their own records. The Admin dashboard reports counts, manages accounts and listings, reviews requests, assigns volunteers and reads the audit history.

Passwords use PBKDF2-HMAC-SHA-256 with a random per-account salt. Password policy: at least 8 characters, uppercase, lowercase, digit and symbol. Password reset shows a demonstration OTP in the app, expires it after two minutes, and permits at most three code attempts.

Record files are UTF-8 text. Text fields are Base64 URL encoded so delimiters in names or descriptions do not corrupt records. Saves use a temporary file and replace the previous file; malformed individual rows are skipped when loading. `history.txt` is append-only. The core files are `users.txt`, `donations.txt`, `requests.txt`, `deliveries.txt`, and `history.txt`.

## OOP examples

- **Encapsulation:** record fields are kept inside their classes; user fields are private and accessed through methods.
- **Inheritance and abstraction:** abstract `User` holds common account data; role classes extend it.
- **Polymorphism:** each role supplies its own `dashboard()` implementation.
- **Interface:** `ManagementService` defines the shared record access contract that `Platform` implements.

## Notes

Dates use ISO format `YYYY-MM-DD`. Expired food is hidden from eligible listings and cannot receive new requests. A local text-file project is intended for learning and a single-user demonstration; it is not designed for simultaneous multi-user access across machines.
