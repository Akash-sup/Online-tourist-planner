# Online Tourist Planner
### Java + JDBC + MySQL + Swing Desktop Application

---

## Features Implemented

| # | Feature |
|---|---------|
| 1 | Admin & End User login |
| 2 | Admin: Add / Modify / Delete Vehicles |
| 3 | Admin: View all travel plans |
| 4 | Admin: Manage Packages (Destinations, Food, Accommodation, Sightseeing) |
| 5 | Admin: Schedule a Package + Vehicle |
| 6 | End User: View all Destinations & Facilities |
| 7 | End User: Book package via Credit Card |
| 8 | Vehicle conflict prevention (same vehicle ≠ two overlapping schedules) |
| 9 | Admin: Performance analytics (revenue per package, vehicle engagement) |
| 10 | Admin: Reports (bookings, vehicles engaged, total revenue) |
| 11 | Booking confirmation dialog shown after payment |

---

## Prerequisites

- **JDK 8+** installed
- **MySQL 8.x** running locally (`localhost:3306`)
- **Eclipse IDE** (any edition — tested on Eclipse IDE for Java Developers 2023+)
- **MySQL Connector/J 8.3.0 JAR** — download from:
  https://dev.mysql.com/downloads/connector/j/
  *(Choose "Platform Independent", download the ZIP, extract the JAR)*

---

## Setup Steps

### 1. Database Setup

Open **MySQL Workbench** (or MySQL CLI) and run:

```sql
source F:/Anudip/TouristPlanner/sql/schema.sql
```

Or open the file in Workbench and press **Execute (⚡)**.

This creates the `tourist_planner` database with all tables and seed data.

---

### 2. Add MySQL JAR to the Project

1. Download `mysql-connector-j-8.3.0.jar`
2. Copy it to `F:\Anudip\TouristPlanner\lib\`

---

### 3. Import into Eclipse

1. Open Eclipse → **File → Import → Existing Projects into Workspace**
2. Browse to `F:\Anudip\TouristPlanner`
3. Click **Finish**

> The `.classpath` already references `lib/mysql-connector-j-8.3.0.jar` so Eclipse will pick it up automatically.

---

### 4. Run the Application

1. In Eclipse, open `src/com/touristplanner/Main.java`
2. Right-click → **Run As → Java Application**

---

## Default Login Credentials

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| End User | Register from the Login screen | — |

---

## Project Structure

```
TouristPlanner/
├── sql/schema.sql          ← Run this first in MySQL
├── lib/                    ← Place mysql-connector-j JAR here
├── .project                ← Eclipse project file
├── .classpath              ← Eclipse classpath (JAR already linked)
└── src/com/touristplanner/
    ├── Main.java           ← Entry point
    ├── db/DBConnection.java
    ├── model/              ← User, Vehicle, Package, Schedule, Booking
    ├── dao/                ← JDBC data access objects
    ├── service/            ← Business logic layer
    └── ui/
        ├── LoginFrame.java
        ├── admin/          ← Vehicle, Package, Schedule, Reports panels
        └── user/           ← Destinations, Booking, My Bookings panels
```

---

## Notes

- MySQL connection defaults: `root / root @ localhost:3306`
- To change credentials, edit `src/com/touristplanner/db/DBConnection.java` (lines 8-10)
- Vehicle conflict detection: if a vehicle is already scheduled for overlapping dates, the system will refuse the new schedule with an error message
