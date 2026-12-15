<div align="center">

# 🧺 Laundry Service Management System

**A Java Swing desktop app for running a laundry shop: customers, services, orders, payments, and reports.**

![Java](https://img.shields.io/badge/Java-17+-orange)
![GUI](https://img.shields.io/badge/GUI-Java%20Swing-blue)
![Database](https://img.shields.io/badge/Database-MariaDB%20(JDBC)-blue)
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
| Main dashboard | ✅ Done |
| Customer management (add, search, update, delete) | ✅ MariaDB persistence |
| Services | ✅ MariaDB persistence |
| Orders and status workflow | ✅ MariaDB persistence |
| Payments and receipts | ✅ MariaDB persistence |
| Reports | ✅ Reads persisted orders |
| MariaDB database (JDBC) | ✅ Connected |

> Customer, service, order, and payment records are stored in the `laundry_service` MariaDB database. Customers with order history are archived rather than permanently deleted, preserving those orders.

### Done so far
- Dashboard with welcome text and quick actions for Customers and Services
- Customer, service, order, and payment screens backed by MariaDB using JDBC
- Customer Refresh reloads changes made directly in phpMyAdmin; customer deletion archives customers with orders
- Reports generated from persisted order data
- Confirm-before-exit behavior from the Exit button and window close control
- Shared styling through `UIStyle`
- GUI sources compile successfully

### Next steps
- [ ] Add further validation and workflow tests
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

### December 11, 2026
- Removed the temporary admin login and password setup; the dashboard opens directly.
- Updated customer contact-number validation to accept spaces and hyphens while requiring 7–15 digits.
- Added customer validation test cases for formatted, short, long, and invalid contact numbers.
- Updated README run instructions with the compile commands.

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
├── model/          (planned) Customer, ServiceType, LaundryOrder, Payment, OrderStatus
├── service/        (planned) business logic, e.g. OrderManager
├── exception/      (planned) custom exceptions
├── schema.sql      MariaDB database schema
└── README.md
```

| Layer | Responsibility |
|-------|----------------|
| `gui` | Display only. Read input, call methods, show messages. |
| `model` | Plain data classes with private fields, constructors, getters/setters. |
| `service` | Rules and validation (status workflow, charge computation, ArrayList handling). |
| `dao` | All SQL. Nothing else touches the database. |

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
