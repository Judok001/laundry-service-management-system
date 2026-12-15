<div align="center">

# 🧺 Laundry Service Management System

**A Java Swing desktop app for running a laundry shop: customers, services, orders, payments, and reports.**

![Java](https://img.shields.io/badge/Java-17+-orange)
![GUI](https://img.shields.io/badge/GUI-Java%20Swing-blue)
![Database](https://img.shields.io/badge/Database-MariaDB%20(JDBC)-blue)
![Status](https://img.shields.io/badge/Status-Completed-brightgreen)

Final project for **CS/IT OOPROG21** (Java Object-Oriented Programming)

</div>

---

## 📖 About

The Laundry Service Management System is a Java Swing desktop application for managing a laundry shop's customers, services, orders, payments, and daily reports. It uses MariaDB so records are saved between app sessions and can also be inspected in phpMyAdmin.

## ✅ What the Project Does

- **Dashboard:** Navigate between the system's main sections.
- **Customers:** Add, search, update, and remove customer records. Customers with order history are archived instead of hard-deleted, preserving historical records. Refresh reloads customer changes made directly in the database.
- **Services:** Add, update, and delete laundry services and their per-kilogram rates. The starter services are Wash & Fold (₱70/kg), Dry Cleaning (₱90/kg), and Bedding (₱65/kg).
- **Orders:** Create and search orders, filter by status, calculate charges from service rate and weight, and apply an optional 20% rush fee. The original rate and order details are retained for history.
- **Order tracking:** Move orders through **Received → Washing → Ready for Pickup → Released**. An unpaid order can be cancelled only while it is Received; an order must be fully paid before it can be released.
- **Payments and receipts:** Record full payment, calculate change, preview a receipt, and send it to the printer.
- **Reports:** Generate a daily order summary showing received, completed, and pending orders, sales, and payments collected; also view open pending orders.
- **Database:** Store customers, services, orders, and payments in MariaDB through JDBC.
- **VS Code launch:** Build and run the desktop app from VS Code with F5.

---

## 🚦 Project Status

| Module | Status |
|--------|--------|
| Main dashboard and navigation | ✅ Complete |
| Customer management | ✅ Complete; MariaDB-backed |
| Service management | ✅ Complete; MariaDB-backed |
| Orders and status workflow | ✅ Complete; MariaDB-backed |
| Payments and printable receipts | ✅ Complete; MariaDB-backed |
| Daily and pending-order reports | ✅ Complete |
| MariaDB integration and schema | ✅ Complete |
| VS Code build and F5 launch setup | ✅ Complete |

> Customer, service, order, and payment records are stored in the `laundry_service` MariaDB database. Customers with order history are archived rather than permanently deleted, preserving those orders.

The project is considered complete for its current scope. The database protects order and payment history: linked customers are archived, and orders/payments cannot be permanently deleted through the normal workflow.

## 🔄 How the System Works

1. **Start the database and app.** Start MariaDB in XAMPP, then run the project from VS Code with F5. The app connects to the `laundry_service` database using JDBC.
2. **Load or manage shop data.** The customer and service screens read records from MariaDB. Changes made in the app are saved to the database; use **Refresh** in Customers to reload direct customer edits made in phpMyAdmin.
3. **Create an order.** Select an active customer and a service, enter the laundry weight, and optionally choose rush service. The charge is calculated as `weight × service rate`; rush service adds 20%. The database stores the rate used for the order so later service-rate changes do not rewrite old charges.
4. **Process the laundry.** Advance an order through Received, Washing, and Ready for Pickup. Only an unpaid Received order may be cancelled.
5. **Take payment and release.** Select an order, enter the amount paid, and confirm. The system requires payment to cover the full charge, stores the payment, calculates change, and prepares a receipt that can be printed. A paid order can then be advanced to Released.
6. **Review activity.** Choose a date in Reports to see that day's order counts, sales, collected payments, and still-open orders. Cancelled orders are excluded from the daily totals.

## 📅 Development Log

### Day 1 — December 7, 2026
- Set up the Java Swing dashboard and the first customer management screen.
- Prepared the customer GUI with sample data, leaving business logic for Ompad.
- Documented the project plan, team responsibilities, and next steps.

### Day 2 — December 8, 2026
- Added the Services screen with sample service data and disabled action buttons; no service logic was added.
- Added Services to the sidebar and dashboard quick actions.
- Simplified the dashboard code and added comments to explain screen navigation.
- Compiled all Java GUI sources successfully.

### December 11, 2026
- Removed the temporary admin login and password setup; the dashboard opens directly.
- Updated customer contact-number validation to accept spaces and hyphens while requiring 7–15 digits.
- Added customer validation test cases for formatted, short, long, and invalid contact numbers.
- Updated README run instructions with the compile commands.

### December 15, 2026 — Project completion
- Connected customer, service, order, payment, and report screens to MariaDB using JDBC.
- Added database rules to calculate order totals, enforce the order and payment workflow, and preserve historical records.
- Added customer archiving for customers with orders and a customer Refresh action for database changes made in phpMyAdmin.
- Added a VS Code build task and F5 launch configuration so the app can be started without manually entering compile and run commands.
- Compiled the Java application and verified the VS Code launch configuration and build task.

---

## 🛠 Tech Stack

| Part | Technology |
|------|------------|
| Language | Java 17+ |
| GUI | Java Swing |
| Database | MariaDB via XAMPP and JDBC |
| Version control | Git and GitHub |

---

## ▶️ How to Run

1. Install **JDK 17 or newer**.
2. Clone the repo:
   ```bash
   git clone https://github.com/Judok001/laundry-service-management-system.git
   ```
3. Open the repository root folder in VS Code (the folder containing `schema.sql`).
4. Start MySQL/MariaDB in XAMPP and import `schema.sql` into phpMyAdmin if you have not already.
   The schema seeds the default laundry services, including Wash & Fold at ₱70/kg.
5. Install the **Extension Pack for Java** in VS Code if it is not already installed.
6. Open **Run and Debug** (`Ctrl+Shift+D`), select **Run Laundry Service Management System**,
   and press **F5**. VS Code builds the app and includes the MariaDB JDBC driver automatically.

The default database connection is `jdbc:mariadb://127.0.0.1:3306/laundry_service` with user
`root` and a blank password. If your MariaDB credentials differ, set them in the VS Code
process environment before opening the project:
   ```powershell
   $env:LAUNDRY_DB_USER = "root"
   $env:LAUNDRY_DB_PASSWORD = "your-password"
   ```

Alternatively, compile and start the GUI from PowerShell:
   ```powershell
   javac -cp ".;lib\mariadb-java-client-3.5.3.jar" -d out gui\*.java database\*.java
   java -cp "out;lib\mariadb-java-client-3.5.3.jar" gui.MainDashboard
   ```

The application loads records from `laundry_service` and saves changes as you make them.
Use **Refresh** in Customers after making direct database changes in phpMyAdmin.

---

## 🗂 Project Structure

```
laundry-service-management-system/
├── gui/            Swing screens (MainDashboard, CustomerPanel, UIStyle, ...)
├── database/       MariaDB JDBC repository
├── lib/            MariaDB Connector/J driver
├── laundry/        OOP customer model, service manager, and validation classes
├── schema.sql      MariaDB database schema
└── README.md
```

---

## 👥 Team and Ownership

| Member | Role | Owns |
|--------|------|------|
| **Ladaga** | GUI design / Database | `gui/`, `schema.sql`, `dao/` |
| **Ompad** | Functionality | `model/`, `service/`, `exception/` |
| **Pogoy** | ERD / Documents | ERD, project documentation, AI declaration form |

---

## 🤝 Contributor Guide

### Golden rules
1. **Pull before you start.** Every time.
2. **Work only in the files you own.** If you must edit someone else's file, tell them first.
3. **Commit small and often** with clear messages.
4. **Never push code that doesn't compile.**
5. **Use your own GitHub account** so the commit history shows your contribution.

### Daily workflow
```bash
git pull                          # get the latest changes
# ...do your work...
git add .
git commit -m "Add customer search validation"
git push
```

### Commit message style
Start with a verb and say what changed:

| ✅ Good | ❌ Avoid |
|---------|----------|
| `Add CustomerPanel table and form` | `update` |
| `Fix empty-name validation in customer form` | `fixed stuff` |
| `Create schema.sql with sample data` | `final` |

### If `git push` is rejected
```bash
git pull          # then push again
git push
```

### If you get a merge conflict
1. Open the file and look for `<<<<<<<`, `=======`, `>>>>>>>`.
2. Keep the correct code and delete the markers.
3. `git add .` then `git commit -m "Resolve merge conflict in <file>"` then `git push`.
4. Not sure? Ask the teammate who owns the file.

### Coding conventions
- Class names `PascalCase`, methods and variables `camelCase`.
- All fields `private`; use getters and setters.
- **No business logic inside button listeners.** Listeners read input, validate basics, and call a method.
- Use `ArrayList` for in-memory collections.
- Use `try-catch` so bad input never crashes the app.
- Use `PreparedStatement` for every SQL query.
- Give Swing components clear names: `txtCustomerName`, `btnAdd`, `tblCustomers`.
- Use fake sample data only. No real customer information.

### Hooking GUI to logic
GUI panels should call methods like these (names to be agreed with the logic owner):
```java
onAddCustomer(name, contact, address)
onUpdateCustomer(id, name, contact, address)
onDeleteCustomer(id)
onCreateOrder(customerName, serviceName, weight, isRush)
onAdvanceStatus(orderNo)
onConfirmPayment(orderNo, amount)
onGenerateDailySummary(date)
```

---

## 📋 Order Workflow (Target Design)

```
RECEIVED → WASHING → READY_FOR_PICKUP → RELEASED
```
- Statuses move forward only; no skipping or going back.
- An order can be cancelled only while `RECEIVED`.
- An order cannot be `RELEASED` unless fully paid.
- Released orders cannot be edited or deleted.

---

## 🎓 Course Info

- **Course:** CS/IT OOPROG21
- **Presentations:** December 11, 14, and 16, 2026
- **Requirements:** Java Swing GUI, 5+ classes, ArrayList, exception handling, validation, report output
- **Optional bonus:** MySQL database integration
