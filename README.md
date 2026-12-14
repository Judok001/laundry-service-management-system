<div align="center">

# 🧺 Laundry Service Management System

**A Java Swing desktop app for running a laundry shop: customers, services, orders, payments, and reports.**

![Java](https://img.shields.io/badge/Java-17+-orange)
![GUI](https://img.shields.io/badge/GUI-Java%20Swing-blue)
![Database](https://img.shields.io/badge/Database-MySQL%20(planned)-lightgrey)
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
| Customer management (add, search, update, delete) | ✅ Done (sample data only) |
| Services | ✅ GUI only (sample data) |
| Orders and status workflow | ✅ GUI only (sample data) |
| Payments and receipts | ✅ GUI only (sample data) |
| Reports | ✅ GUI only (sample data) |
| MySQL database (persistence) | ⏳ Planned |

> ⚠️ Customer records are stored in memory only and are lost when the app closes. Database support is not built yet.

### Done so far
- Dashboard with welcome text and quick actions for Customers and Services
- Customer screen with sample records and add, search, update, delete actions
- Services screen with a sample table and disabled action placeholders
- Orders, Payments, and Reports panels available from the sidebar and dashboard
- Confirm-before-exit behavior from the Exit button and window close control
- Shared styling through `UIStyle`
- GUI sources compile successfully

### Next steps
- [ ] Model classes (`Customer`, `ServiceType`, `LaundryOrder`, `Payment`, `OrderStatus`)
- [ ] Custom exceptions and validation logic
- [ ] `schema.sql` and database connection (JDBC)
- [ ] Save customer records so they persist after closing
- [ ] Services logic and persistence
- [ ] Orders, Payments, Reports panels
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
| Database | MySQL via XAMPP and JDBC (planned) |
| Version control | Git and GitHub |

---

## ▶️ How to Run

1. Install **JDK 17 or newer**.
2. Clone the repo:
   ```bash
   git clone https://github.com/Judok001/laundry-service-management-system.git
   ```
3. Open the folder in your IDE (VS Code, IntelliJ, or NetBeans).
4. Run `gui/MainDashboard.java`.

No database is needed for the current version.

*(Once the database is added: start Apache and MySQL in XAMPP, import `schema.sql` in phpMyAdmin, and add the MySQL Connector/J `.jar` to the project libraries.)*

---

## 🗂 Project Structure

```
laundry-service-management-system/
├── gui/            Swing screens (MainDashboard, CustomerPanel, UIStyle, ...)
├── model/          (planned) Customer, ServiceType, LaundryOrder, Payment, OrderStatus
├── service/        (planned) business logic, e.g. OrderManager
├── dao/            (planned) database classes using JDBC
├── exception/      (planned) custom exceptions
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
