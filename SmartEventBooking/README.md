# 🎟 Smart Event & Ticket Booking System

A complete Java Swing desktop application featuring JDBC (MySQL), Multithreading, OOP, and Exception Handling — ideal for a 4th-semester Java lab project.

---

## 📁 Project Structure

```
SmartEventBooking/
├── database_setup.sql                   ← Run this first in MySQL
├── README.md
└── src/
    └── com/smartevent/
        ├── db/
        │   └── DatabaseConnection.java  ← Singleton JDBC connection
        ├── model/
        │   ├── Event.java               ← OOP: Event entity
        │   ├── User.java                ← OOP: User/Participant entity
        │   └── Booking.java             ← OOP: Booking entity
        ├── dao/
        │   ├── EventDAO.java            ← CRUD for Events
        │   ├── UserDAO.java             ← CRUD for Users
        │   └── BookingDAO.java          ← CRUD for Bookings
        └── ui/
            ├── UIConstants.java         ← Colors, fonts, factory methods
            ├── DashboardPanel.java      ← Stats + Featured events + Live clock
            ├── EventPanel.java          ← Create/Edit/Delete/Search events
            ├── BookingPanel.java        ← Book tickets, countdown timer, export
            ├── ParticipantPanel.java    ← Register/view participants
            └── MainFrame.java          ← Main JFrame + entry point (main())
```

---

## ⚙️ Prerequisites

| Requirement     | Version     |
|-----------------|-------------|
| Java JDK        | 11 or later |
| MySQL Server    | 8.0+        |
| MySQL Connector | 9.x (JDBC)  |

Download MySQL Connector/J from:  
https://dev.mysql.com/downloads/connector/j/

---

## 🚀 Setup Steps

### Step 1 — Database Setup

1. Open MySQL Workbench or the MySQL CLI.
2. Run the SQL file:

```sql
source /path/to/SmartEventBooking/database_setup.sql;
```

This creates:
- Database: `smart_event_booking`
- Tables: `Events`, `Users`, `Bookings`
- Sample data (5 events, 3 users)

### Step 2 — Configure Database Credentials

Open `src/com/smartevent/db/DatabaseConnection.java` and set:

```java
private static final String USER     = "root";       // your MySQL user
private static final String PASSWORD = "your_pass";  // your MySQL password
```

### Step 3 — Compile

```bash
# From the SmartEventBooking/ directory
# Make sure mysql-connector-j-x.x.x.jar is in ./lib/

mkdir -p out

javac -cp "lib/mysql-connector-j-9.x.x.jar" \
      -d out \
      src/com/smartevent/db/*.java \
      src/com/smartevent/model/*.java \
      src/com/smartevent/dao/*.java \
      src/com/smartevent/ui/*.java
```

### Step 4 — Run

```bash
java -cp "out:lib/mysql-connector-j-9.x.x.jar" com.smartevent.ui.MainFrame
# Windows: use semicolons → "out;lib/mysql-connector-j-9.x.x.jar"
```

### Using an IDE (IntelliJ IDEA / Eclipse)

1. Create a new Java project.
2. Copy the `src/` folder into the project.
3. Add `mysql-connector-j.jar` to the project libraries.
4. Set `MainFrame` as the run configuration.
5. Run!

---

## 🌟 Features Overview

### 📊 Dashboard Tab
- **4 stat cards** — Total Events, Bookings, Users, Seats Sold
- **Live clock** — Updates every second via a daemon thread (multithreading)
- **Featured Events strip** — Highlighted events with category colors

### 📅 Events Tab
- **Create** events with name, date, time, venue, category, seats, description
- **Update** selected events (populate form on row click)
- **Delete** events (with confirmation dialog)
- **Search** by keyword + category filter
- **Color-coded categories** in the JTable — Music=Blue, Tech=Green, etc.
- **⭐ Featured** checkbox for featured event section

### 🎟 Book Tickets Tab
- **Event & participant dropdowns** populated from DB
- **💺 Live seat counter** — shows available/total, color changes (green→yellow→red)
- **⏰ Countdown timer** — shows days/hours/minutes/seconds to event (live thread)
- **🔔 Popup notification** on successful booking with all booking details
- **📄 Export** all bookings to a formatted text file

### 👤 Participants Tab
- **Register** new participants (name, email, phone)
- Email validation
- Duplicate email detection
- View all registered participants in a styled table

### 🌙 Dark Mode Toggle
- Header button switches between dark and light theme

---

## 🧑‍💻 OOP Concepts Used

| Concept             | Where Used                                          |
|---------------------|-----------------------------------------------------|
| Classes & Objects   | `Event`, `User`, `Booking` model classes            |
| Encapsulation       | Private fields + public getters/setters in models   |
| Abstraction         | DAO layer abstracts all SQL from UI                 |
| Inheritance         | Swing components extended for custom rendering      |
| Exception Handling  | try-catch-finally throughout all DAO methods        |

## 🔀 Multithreading Used

| Thread              | Purpose                                             |
|---------------------|-----------------------------------------------------|
| Clock Thread        | Updates the header clock every second               |
| Countdown Thread    | Counts down to next event, restarts on selection    |

Both threads are daemon threads — they auto-stop when the app closes.

---

## 🗄️ Database Schema

```sql
Events   (id, name, event_date, event_time, venue, category,
          total_seats, available_seats, description, is_featured)

Users    (id, name, email, phone)

Bookings (id, event_id → Events, user_id → Users, 
          seats_booked, booking_date, status)
```

---

## 🎨 GUI Color Palette

| Color              | Hex       | Used For                        |
|--------------------|-----------|---------------------------------|
| Background Dark    | `#121223` | Main background                 |
| Card Background    | `#1e1e37` | Panels/cards                    |
| Accent Purple      | `#8250ff` | Primary accent, borders, tabs   |
| Accent Pink        | `#ff468c` | Bookings, featured highlights   |
| Accent Cyan        | `#00c8d2` | Clock, counters, info labels    |
| Accent Yellow      | `#ffc832` | Featured star, dark mode btn    |
| Success Green      | `#32d282` | Availability, status OK         |
| Danger Red         | `#ff5050` | Errors, sold out                |
| Warning Orange     | `#ffa532` | Low availability, warnings      |

---

## 📊 GUI Screenshots (Description)

### Dashboard
```
┌──────────────────────────────────────────────────────────┐
│ 🎟 Smart Event Booking         🕐 2026-05-01  14:23:01  │
├───────────┬───────────┬───────────┬──────────────────────┤
│📅 Events  │🎫 Bookings│👤 Users   │ 💺 Seats Sold        │
│    5      │    12     │    3      │       28             │
├───────────┴───────────┴───────────┴──────────────────────┤
│ ⭐ Featured Events                                        │
│ ┌──────────────┐ ┌──────────────┐ ┌──────────────┐      │
│ │Future Beats  │ │AI Summit     │ │ (empty)      │      │
│ │Music         │ │Technology    │ │              │      │
│ │2026-05-15    │ │2026-04-20    │ │              │      │
│ │500 seats left│ │300 seats left│ │              │      │
│ └──────────────┘ └──────────────┘ └──────────────┘      │
└──────────────────────────────────────────────────────────┘
```

### Events Tab
- Left: JTable with color-coded category column
- Right: Form with inputs + Create/Update/Delete/Clear buttons

### Book Tickets Tab
- Left: Event dropdown, live seat counter, countdown timer, user dropdown, seat spinner, Book button
- Right: Booking history JTable

---

## 📦 Dependencies

- `mysql-connector-j-9.x.x.jar` — MySQL JDBC Driver (add to `/lib` folder)
- Java standard library (Swing, AWT, java.time, java.sql)

No other external libraries required.

---

*Built for 4th Semester Java Lab — combining Swing, JDBC, OOP, Multithreading & Exception Handling.*
