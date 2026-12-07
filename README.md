# Laundry Service Management System

A Java Swing desktop application for laundry shop operations, currently focused on the main dashboard and customer management. Built as the final project for **CS/IT OOPROG21** (Java Object-Oriented Programming).

---

## About the System

The project is being developed in stages. The current version provides a dashboard and a customer screen where staff can:

- View sample customer records
- Add, search, update, and delete customer records

Customer records currently exist only while the application is open; they are not saved to a database yet.

---

## Tech Stack

| Part | Technology |
|------|------------|
| Language | Java 17+ |
| GUI | Java Swing |
| Database | Planned: MySQL via XAMPP and JDBC |
| Version control | Git and GitHub |

---

## Current Features

- Dashboard with navigation to the customer screen
- Customer table with sample records and add, search, update, and delete actions

Services, orders, payments, reports, and database persistence are outside the current scope and may be added later.

---

## Today's Accomplishments

- Focused the application on the dashboard and customer management, other modules are hidden from navigation for now.
- Updated the dashboard with a customer-focused welcome message and an **Open Customers** quick action.
- The customer screen displays sample records and supports adding, searching, updating, and deleting customers. Changes are temporary and are lost when the application closes.
- Verified that the Java GUI sources compile successfully.

## Next Steps

- [ ] Save customer records so they persist after the application closes
- [ ] Consider adding services, orders, payments, and reports after the current scope is complete

---

## Current UI

The dashboard currently opens `MainDashboard` and `CustomerPanel`, styled with `UIStyle`. Other panel source files remain in the repository for possible later use, but they are not linked in the current navigation.

---

## How to Run

Open the project in an IDE and run `gui/MainDashboard.java`. The current version uses sample customer records and does not require a database.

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
