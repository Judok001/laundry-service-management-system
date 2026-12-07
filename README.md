# Laundry Service Management System

A Java Swing desktop application for managing laundry shop operations: customers, services, orders, payments, and reports. Built as the final project for **CS/IT OOPROG21** (Java Object-Oriented Programming).

---

## About the System

Small laundry shops often track orders on paper, which leads to lost claim slips, wrong charges, and no record of daily sales. This system replaces that with a simple desktop app where staff can:

- Register customers and manage laundry service types and rates
- Create laundry orders and compute charges automatically (weight x rate, with an optional rush fee)
- Track each order through its workflow: **Received -> Washing -> Ready for Pickup -> Released**
- Record payments, compute change, and generate customer receipts
- View daily service summaries and pending order reports

**Intended users:** laundry shop staff/cashiers and the shop owner/manager.

---

## Tech Stack

| Part | Technology |
|------|------------|
| Language | Java 17+ |
| GUI | Java Swing |
| Database | MySQL (via XAMPP) with JDBC |
| Version control | Git and GitHub |

---

## Target System Features

1. **Customer Management**: add, view, search, update, delete (blocked if the customer has orders)
2. **Service Management**: add, view, update rates, delete (blocked if the service is used in an order)
3. **Order Management**: create orders, search/filter by status, advance status in valid order only, cancel (only while Received)
4. **Payment**: validate amount, compute change, mark as paid (an order cannot be Released unless paid)
5. **Receipts**: generate a text receipt for each order
6. **Reports**: daily service summary and pending orders list
7. **Validation and error handling**: empty fields, invalid numbers, duplicates, invalid status changes, using try-catch and custom exceptions
8. **Data persistence**: records saved in MySQL and kept after the app is closed

---

## Progress

### Done (December 7, 2026)
- [x] GitHub repository created for the project
- [x] Created a separate `dashboard-ui` branch for the GUI/Dashboard work
- [x] Main laundry dashboard UI (Java Swing) added in the `gui` package and committed to the `dashboard-ui` branch
- [x] Renamed `dashboard-ui` to `main`, made `main` the default branch, and removed the old branch after confirming the dashboard work was on `main`

### Remaining
**UI (`gui`)**
- [ ] Finish remaining panels: Customers, Services, Orders, Payments, Reports
- [ ] Connect button actions to logic methods

**Model (`model`)**
- [ ] `Customer`, `ServiceType`, `LaundryOrder`, `Payment`, `OrderStatus`

**Logic (`service`, `exception`)**
- [ ] `OrderManager` (ArrayList handling, charge computation, status workflow, validation)
- [ ] Custom exceptions: `InvalidInputException`, `InvalidStatusChangeException`, `DuplicateRecordException`

**Database (`dao`)**
- [ ] `schema.sql` (database `laundry_db`, tables, sample data)
- [ ] `DBConnection` and DAO classes (INSERT, SELECT, UPDATE, DELETE using PreparedStatement)
- [ ] Test that records persist after reopening the app

**Documentation**
- [ ] Project documentation (title page, description, objectives, features, class descriptions, screenshots, sample report, member contributions)
- [ ] AI Usage Declaration Form, rubric, and evaluation sheet

---

## Planned Project Structure

```
laundry/
  model/       Customer, ServiceType, LaundryOrder, Payment, OrderStatus
  dao/         DBConnection, CustomerDAO, ServiceTypeDAO, OrderDAO, PaymentDAO
  service/     OrderManager
  exception/   InvalidInputException, InvalidStatusChangeException, DuplicateRecordException
  gui/         MainDashboard, CustomerPanel, ServicePanel, OrderPanel, PaymentPanel, ReportPanel
  Main.java
```

---

## How to Run (once the database is ready)

1. Start **Apache** and **MySQL** in XAMPP.
2. Open phpMyAdmin and import `schema.sql`.
3. Add the MySQL Connector/J `.jar` to the project libraries.
4. Run `Main.java`.

---

## Team

| Member | Role |
|--------|------|
| Ladaga | GUI design/Database |
|Ompad | Functionality |
| Pogoy | ERD/Documents |

---

## Course Info

- **Course:** CS/IT OOPROG21
- **Presentation dates:** December 11, 14, and 16, 2026



I want u to add in acomplishment that we add also a branch GUI for Dashboard
