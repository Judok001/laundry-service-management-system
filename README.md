<div align="center">

# 🧺 Laundry Service Management System

**A Java Swing desktop app for running a laundry shop: customers, services, orders, payments, and reports.**

![Java](https://img.shields.io/badge/Java-17+-orange)
![GUI](https://img.shields.io/badge/GUI-Java%20Swing-blue)
![Database](https://img.shields.io/badge/Database-MariaDB-blue)
![Status](https://img.shields.io/badge/Status-In%20Development-yellow)

Final project for **CS/IT OOPROG21** (Java Object-Oriented Programming)

</div>

---

## 📖 About

Small laundry shops often track orders on paper, which leads to lost claim slips, wrong charges, and no record of daily sales. This system replaces that with a simple desktop app for shop staff and the owner/manager.

**The finished system will let staff:**
- Register customers and manage service types and rates
- Create orders with automatic charge computation (weight x rate, optional rush fee)
- Track orders through **Received → Washing → Ready for Pickup → Released**
- Record payments, compute change, and print receipts
- View daily summaries and pending-order reports

---

## 🚦 Project Status

| Module | Status |
|--------|--------|
| Main dashboard | Navigation and recent saved orders |
| Customer management (add, search, update, delete) | Connected to MariaDB |
| Services | Connected to MariaDB |
| Orders and status workflow | Connected to MariaDB |
| Payments and receipts | Connected to MariaDB |
| Reports | Connected to MariaDB |
| Database persistence | MariaDB via JDBC |

### Done so far
- Dashboard with quick actions and recent orders loaded from MariaDB
- Customer and service screens that save changes to MariaDB
- Database-backed orders, payments, receipts, and daily reports
- Confirm-before-exit behavior from the Exit button and window close control
- Shared styling through `UIStyle`
- GUI sources compile successfully

### Next steps
- [ ] Model classes (`Customer`, `ServiceType`, `LaundryOrder`, `Payment`, `OrderStatus`)
- [ ] Custom exceptions and validation logic
- [x] Database schema in `schema.sql`
- [x] Java database connection (JDBC)
- [x] Save customer records so they persist after closing
- [x] Services logic and persistence
- [x] Orders, Payments, Reports panels
- [ ] Project documentation and AI Usage Declaration Form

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

---

## 🛠 Tech Stack

| Part | Technology |
|------|------------|
| Language | Java 17+ |
| GUI | Java Swing |
| Database | MariaDB via XAMPP and MariaDB Connector/J |
| Version control | Git and GitHub |

---

## ▶️ How to Run

1. Install **JDK 17 or newer**.
2. Clone the repo:
   ```bash
   git clone https://github.com/Judok001/laundry-service-management-system.git
   ```
3. Start **MySQL** in XAMPP. If you still need the tables, follow [Database setup](#database-setup).
4. Open PowerShell in the project folder and run this command.

   ```powershell
   powershell -ExecutionPolicy Bypass -File .\run.ps1
   ```

The launcher downloads MariaDB Connector/J on its first connected run, compiles the Swing app, and opens the dashboard. It connects to `laundry_service` on `127.0.0.1:3306` by default using the local XAMPP `root` account with an empty password. On an empty database, add one customer under **Customers** and one service under **Services** before creating the first order. After saving an order, open **Dashboard** to see it under **Recent orders**. [MariaDB Connector/J documentation](https://mariadb.com/docs/connectors/mariadb-connector-j/installing-mariadb-connectorj)

To preview the sample screens without a database, use `powershell -ExecutionPolicy Bypass -File .\run.ps1 -Demo`.

### Create, read, update, and delete records

Open **Customers** or **Services** in the connected app.

1. **Create** by filling in the form and clicking **Add**. MariaDB generates the ID.
2. **Read** the saved records in the table. On **Customers**, use **Search** to find a name or contact number.
3. **Update** by selecting a row, editing the form, and clicking **Update**.
4. **Delete** by selecting a row, clicking **Delete**, and confirming. Records linked to an order stay in the database so the order history remains complete.

In phpMyAdmin, open **laundry_service** and click **Browse** next to **customers** or **services** to see the saved changes. To try the full CRUD cycle, use a test customer or service before attaching it to an order.

Orders support creating, viewing, and advancing their status. An unpaid order in **Received** can be cancelled. Confirmed payments stay in the payment history and are available through receipts.

## Database setup

### Import the schema in XAMPP

1. In **XAMPP Control Panel**, start **Apache** and **MySQL**. XAMPP uses the MySQL label for its MariaDB service. [XAMPP for Windows FAQ](https://www.apachefriends.org/faq_windows.html)
2. Click **Admin** next to MySQL to open phpMyAdmin. At the server level, choose **Import**, select [schema.sql](schema.sql), leave the format set to **SQL**, and click **Import**. If your team already uses a database named `laundry_service`, choose a separate name in the `CREATE DATABASE` and `USE` lines before importing. [phpMyAdmin import guide](https://docs.phpmyadmin.net/en/latest/import_export.html)
3. Select **laundry_service** in the sidebar, or the name you chose. Look for four tables and the `v_order_details` view. In the **SQL** tab, run `SELECT * FROM v_order_details;`. An empty result is expected on a fresh import.

### How the design follows the app

| Table | Purpose |
|-------|---------|
| `customers` | A generated ID, name, contact number, and address. The contact number is text so leading zeroes and a leading plus sign are preserved. |
| `services` | Each service has a unique name and its current price per kilogram. |
| `laundry_orders` | Each order links to one customer and one service. It stores the weight, rush option, status, dates, and the service rate in effect when the order was created. |
| `payments` | Each order can have one full payment, storing the amount handed over and the payment time. |

I started with the fields on the Swing screens, then used primary and foreign keys to connect the records. Foreign keys also protect customers and services referenced by order history. For pricing, the database copies the current service rate into each new order and calculates the total as weight × rate × 1.20 for rush orders, rounded to two decimal places. Changing the service's current rate leaves earlier charges intact.

The database starts each order at `RECEIVED` and enforces the progression to `WASHING`, `READY_FOR_PICKUP`, and `RELEASED`. Release requires full payment. An unpaid order can move from `RECEIVED` to `CANCELLED`. This design keeps cancelled orders in the history and treats confirmed payments as final. The view joins the tables for the Orders and Receipt screens and calculates change from the cash tendered minus the order total.

### Try an order and payment

Paste the following into the database's **SQL** tab and run it as one batch. It uses fictional data and rolls back the demo rows at the end. The auto-generated ID sequence can still advance.

```sql
START TRANSACTION;

INSERT INTO customers (full_name, contact_number, address)
VALUES ('Demo Customer', '0917-555-0101', 'Demo Address');
SET @customer_id = LAST_INSERT_ID();

INSERT INTO services (service_name, rate_per_kg)
VALUES (CONCAT('Demo Wash & Fold ', LEFT(UUID(), 8)), 45.00);
SET @service_id = LAST_INSERT_ID();

INSERT INTO laundry_orders (customer_id, service_id, weight_kg, is_rush)
VALUES (@customer_id, @service_id, 2.000, 1);
SET @order_id = LAST_INSERT_ID();

UPDATE laundry_orders SET order_status = 'WASHING' WHERE order_id = @order_id;
UPDATE laundry_orders SET order_status = 'READY_FOR_PICKUP' WHERE order_id = @order_id;
INSERT INTO payments (order_id, amount_tendered) VALUES (@order_id, 120.00);
UPDATE laundry_orders SET order_status = 'RELEASED' WHERE order_id = @order_id;

SELECT order_number, customer_name, total_amount, payment_status, change_due, order_status
FROM v_order_details WHERE order_id = @order_id;

ROLLBACK;
```

The result should show a total of **108.00**, change of **12.00**, payment status **PAID**, and order status **RELEASED**. Calculate it by hand as `2 × 45.00 × 1.20 = 108.00`.

### Query the reports

Pending orders are the orders still in progress. Daily payments collected use the order charge after change is returned.

```sql
SELECT order_number, customer_name, service_name, order_status
FROM v_order_details
WHERE order_status IN ('RECEIVED', 'WASHING', 'READY_FOR_PICKUP')
ORDER BY created_at, order_id;

SET @report_day = CURRENT_DATE;
SET @next_day = @report_day + INTERVAL 1 DAY;

SELECT
    (SELECT COUNT(*) FROM laundry_orders
     WHERE created_at >= @report_day AND created_at < @next_day) AS orders_received,
    (SELECT COUNT(*) FROM laundry_orders
     WHERE released_at >= @report_day AND released_at < @next_day) AS orders_released,
    (SELECT COUNT(*) FROM laundry_orders
     WHERE order_status IN ('RECEIVED', 'WASHING', 'READY_FOR_PICKUP')) AS orders_pending_now,
    (SELECT COALESCE(SUM(o.total_amount), 0)
     FROM payments AS p JOIN laundry_orders AS o ON o.order_id = p.order_id
     WHERE p.paid_at >= @report_day AND p.paid_at < @next_day) AS payments_collected;
```

### Configure the database connection

For a different database name or port, set `LAUNDRY_DB_URL` in the PowerShell session before launching, for example `$env:LAUNDRY_DB_URL = 'jdbc:mariadb://127.0.0.1:3307/laundry_service'`. Set `LAUNDRY_DB_USER` and `LAUNDRY_DB_PASSWORD` in the same session if you use different credentials. Keep passwords outside the repository.

---

## 🗂 Project Structure

```
laundry-service-management-system/
├── gui/            Swing screens (MainDashboard, CustomerPanel, UIStyle, ...)
├── model/          (planned) Customer, ServiceType, LaundryOrder, Payment, OrderStatus
├── service/        (planned) business logic, e.g. OrderManager
├── laundry/db/     JDBC queries and connection settings
├── exception/      (planned) custom exceptions
├── schema.sql      MariaDB tables, workflow rules, and order details view
├── run.ps1        Windows launcher
└── README.md
```

| Layer | Responsibility |
|-------|----------------|
| `gui` | Display only. Read input, call methods, show messages. |
| `model` | Plain data classes with private fields, constructors, getters/setters. |
| `service` | Rules and validation (status workflow, charge computation, ArrayList handling). |
| `laundry/db` | SQL queries and database connections. |

---

## 👥 Team and Ownership

| Member | Role | Owns |
|--------|------|------|
| **Ladaga** | GUI design / Database | `gui/`, `schema.sql`, `dao/` |
| **Ompad** | Functionality | `model/`, `service/`, `exception/` |
| **Pogoy** | ERD / Documents | ERD, project documentation, AI declaration form |

### Ompad's Current Functionality Task

Start with customer management only. Services, orders, payments, reports, and database storage are later work.

- Keep the dashboard's job simple: its navigation and **Open Customers** action should open the customer screen.
- Put customer data and rules in a `Customer` model and a small `CustomerManager`; keep button listeners in `CustomerPanel` calling those methods.
- Support adding, updating, deleting, and searching customers. Require a name, contact number, and address; keep customer IDs unique.
- Test valid and empty input, updating and deleting the selected customer, and searching by name or contact number.
- Use in-memory data for now. Customer records do not need to persist after the app closes in this phase.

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
