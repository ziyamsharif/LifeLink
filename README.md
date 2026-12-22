# LifeLink — Emergency Blood Donor Coordination System

A Java Swing desktop application for coordinating emergency blood requests, compatible donors, blood banks, and community donation drives, backed by an MS Access database via UCanAccess.

## Features

- **Multi-Role Accounts & Verification**:
  - **Normal User / Donor (`NormalUser`)**: Search blood requests and available units, create prioritized blood requests, commit to compatible donations, track eligibility and medical restrictions, view/export donation history (`.txt`), browse blood banks and donation drives, respond to notifications, and edit profile settings.
  - **Blood Bank (`BloodBank`)**: Manage blood inventory units, track screening and expiry status, update blood request statuses, and organize donation drives.
  - **Organization (`Organization`)**: Create and manage community donation drives and notifications.
  - **Admin (`Admin`)**: Verify newly registered accounts, apply temporary or permanent medical restrictions to donors, and oversee blood requests and drives.
- **Security & Validation**:
  - Salted `PBKDF2WithHmacSHA256` password hashing (`Validation.hashPassword` / `verifyPassword`).
  - Strict validation for email format, phone numbers (10–15 digits), and passwords (minimum 8 characters with uppercase, lowercase, digit, and special character).
- **Location-Aware Donor Matching**:
  - Structured location fields (`Country`, `City`, `Area`, `Street Address`) geocoded via the OpenStreetMap Nominatim API (`LocationService`) with an offline fallback table.
  - Interchangeable ranking strategies (`UrgencyWeightedStrategy` and `DistanceFirstStrategy`) using Haversine distance calculations.

## Tech Stack

- **Language**: Java (JDK 25)
- **GUI**: Java Swing (`LoginFrame`, `DashboardFrame`)
- **Database**: MS Access (`.accdb`) via `net.sf.ucanaccess:ucanaccess:5.0.1`
- **Build Tool**: Apache Maven (`pom.xml`)

## Project Structure

```text
src/main/java/com/mycompany/emergencyblood/
├── Emergencyblood.java            # Application entry point
├── exception/                     # Custom validation/request exceptions
├── model/                         # Domain models (User, NormalUser, BloodBank, Organization, Admin, BloodRequest, BloodUnit, Donation, DonationDrive, Location, Notification, etc.)
├── repository/                    # Data repositories (UserRepository, BloodBankRepository, DriveRepository)
├── service/                       # Business logic (MatchingService, LocationService, RequestService, EligibilityService, DriveService, NotificationService, RankingStrategy)
├── ui/                            # Swing UI frames (LoginFrame, DashboardFrame)
└── util/                          # Helpers (AppContext, AppData, Database, Validation, DonationHistoryExporter)
```

## Running the Project

1. Open the project in NetBeans or any Maven-capable Java IDE (JDK 21/25+ recommended).
2. Build with Maven (`mvn compile`) or your IDE's build action.
3. Run the main class:
   ```text
   com.mycompany.emergencyblood.Emergencyblood
   ```
   The local database (`emergency_blood.accdb`) is initialized automatically on first launch.
