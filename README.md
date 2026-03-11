# Library Seat Reservation System (LSRS)

A modern, real-time desktop application built purely in Java (Swing) to streamline library seating management. It solves the chaos of double-booked seats and slow check-ins by providing an interactive visual grid, strict time-slot enforcement, and rapid barcode-ready attendance tracking.

---

## 🚀 Key Features

### For Students
- **Real-Time Visual Grid**: See instantly which seats are available (Green) and which are booked (Red).
- **Time-based Booking**: Book seats for strict 1-hour intervals (e.g., `10:00 AM - 11:00 AM`).
- **Future Planning**: Book up to 3 days in advance.
- **My Bookings Dashboard**: Review active and past reservations, and cancel active bookings if attendance hasn't been marked yet.

### For Administrators
- **The "History" View**: View today’s active bookings on the main dashboard, or open a dedicated "History" window to filter and view all past/future bookings by Date.
- **Visual Seat Management**: Open an interactive grid to check real-time availability for any given Date and Time. Also gives the ability to instantly rename or physically delete seats from the library configuration.
- **Continuous Quick Scan**: A dedicated input explicitly built for high-traffic hours. Admins (or barcode scanners) enter an ID and hit Enter. The system instantly finds their active booking for the current hour, marks "Attended", and re-focuses for the next scan without requiring a mouse click.
- **Random Quick-Book**: For walk-ins, just type a Roll Number. The system will locate the very next universally available seat and instantly book it for the current hour.
- **Auto-Cleaning Database**: Past bookings automatically flip their status visually to `COMPLETED` when their time slot expires. 
- **Auto-Refresh**: Live dashboard table naturally refreshes every 5 seconds.

---

## 🛠️ Technologies Used
- **Backend/Logic**: Pure Java (JDK 8+)
- **GUI Framework**: Java Swing with Nimbus Look & Feel Theme applied for a dark, modern aesthetic.
- **Database**: MySQL Server
- **Database Drivers**: JDBC (MySQL Connector)

---

## 🗄️ Database Schema & Setup

### 1. Requirements
- MySQL Server must be installed and running on `localhost:3306`.
- Java Development Kit (JDK) installed.
- Include the `mysql-connector-java.jar` in your classpath.

### 2. Execution
You can set up the database using the provided `schema.sql` script, or run the following queries:

```sql
CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

CREATE TABLE IF NOT EXISTS student_info (
    id INT AUTO_INCREMENT PRIMARY KEY,
    roll_no VARCHAR(20) UNIQUE NOT NULL,
    name VARCHAR(50) NOT NULL,
    Branch VARCHAR(50),
    Section INT,
    Email VARCHAR(100),
    password VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS seats (
    seat_id INT AUTO_INCREMENT PRIMARY KEY,
    seat_number VARCHAR(10) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS bookings (
    booking_id INT AUTO_INCREMENT PRIMARY KEY,
    roll_no VARCHAR(20) NOT NULL,
    seat_id INT NOT NULL,
    booking_date DATE NOT NULL,
    time_slot VARCHAR(30) NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    remarks VARCHAR(255) DEFAULT NULL,
    FOREIGN KEY (roll_no) REFERENCES student_info(roll_no),
    FOREIGN KEY (seat_id) REFERENCES seats(seat_id)
);
```

---

## 💻 How To Run

1. Clone or download the repository to your local machine.
2. Ensure your MySQL database `library_db` is running.
3. Verify `sql_connection.java` connects to your local database correctly (Check the Root password).
4. Compile all Java files:
   ```bash
   javac *.java
   ```
5. Run the Main application:
   ```bash
   java Main
   ```

## 🎨 UI & Design Notes
The project uses a custom `UITheme.java` utility class that overrides fundamental Swing elements. Using the **Nimbus** layout manager alongside carefully curated colors (Teals, Dark Grays, and Whites), the app removes the dated Windows 98 aesthetic associated with typical Java projects and replaces it with a dark-mode Web-App feel. All main dashboards automatically scale and maximize to Full Screen logic.
