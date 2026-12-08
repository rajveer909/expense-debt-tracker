# 💸 Personalized Expense Tracker & Friendship Debt Manager

![Android](https://img.shields.io/badge/Android-Java-green.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-brightgreen.svg)
![MongoDB](https://img.shields.io/badge/Database-MongoDB%20Atlas-forestgreen.svg)
![License](https://img.shields.io/badge/License-MIT-blue.svg)

A modern, full-stack Android application built in **Java** powered by a **Spring Boot** REST API and **MongoDB** database. Designed to manage personal finances, set category budget limits, visualize spending trends through smooth Bezier Spline charts, and seamlessly split shared bills with friends without double-counting debts.

---

## 🌟 Key Features

### 1. 🤝 Friendship Debt Tracker & Smart Bill Splitting
* **No Double Counting:** When splitting a bill (e.g., ₹1,000 for dinner with a friend):
  * **₹500** is recorded as a personal `EXPENSE` (affects your personal charts/analytics).
  * **₹500** is recorded as a `LENT` Debt assigned to your friend (affects Friend balance).
* **Real-time Net Balance:** Automatically calculates who owes whom across multiple shared bills and partial repayments.
* **One-Click Settle Up:** Easily record partial repayments or mark total debts as fully settled.

### 2. 📊 Interactive Analytics & Spline Flow Charts
* **Money Flow Spline Chart:** Interactive `MPAndroidChart` line graph rendering smooth 6-month Bezier curves (`CUBIC_BEZIER`) with semi-transparent green/red gradient fills under the curves.
* **Spending Breakdown Doughnut Chart:** Category-wise spending breakdown with centered totals.
* **Overbudget Alerts:** Automatically isolates and flags category spending that exceeds user-defined budget thresholds.

### 3. 🎯 Personal Budgeting & Category Limits
* Set monthly spend limits across default or custom expense categories.
* Visual progress indicators with dynamic color feedback (Green = Within Limit, Red = Overbudget).

### 4. 🔒 JWT Authentication & Session Persistence
* Stateless JWT security with BCrypt password hashing via Spring Security.
* Automatic session persistence on client via `SessionManager` and `SharedPreferences`.

### 🌙 5. High-Contrast Dark Theme
* Built using Material Design 3 guidelines with persistent state configuration across activity restarts.

---

## 🏗️ Tech Stack & Architecture

```
┌────────────────────────────────────────┐
│           Android Mobile App           │
│    (Java, Material 3, MPAndroidChart)  │
└───────────────────┬────────────────────┘
                    │ REST API / JSON
┌───────────────────▼────────────────────┐
│           Spring Boot Backend          │
│   (Java 21, Spring Security, JWT)      │
└───────────────────┬────────────────────┘
                    │ Spring Data MongoDB
┌───────────────────▼────────────────────┐
│            MongoDB Database            │
│   (Users, Transactions, Budgets, Debts)│
└────────────────────────────────────────┘
```

* **Frontend:** Android (Java), Material Design 3, OkHttp, MPAndroidChart.
* **Backend:** Java 21, Spring Boot 3.4.1, Spring Security, JWT (`jjwt 0.12.3`).
* **Database:** MongoDB (`expense_tracker` database with `users`, `transactions`, `budgets`, `friends`, `debts` collections).

---

## 🚀 Getting Started & Setup

### Prerequisites
* JDK 17 or 21
* Android Studio (Ladybug or newer)
* MongoDB running locally (`mongodb://localhost:27017`) or a MongoDB Atlas URI

### 1. Run the Spring Boot Backend
```bash
# Navigate to project root
cd ExpenseTracker

# Compile and start backend
./gradlew backend:bootRun
```
* The backend server will start on `http://localhost:8080`.

### 2. Run the Android App
1. Open the project in **Android Studio**.
2. Select the `:app` module in the run configurations dropdown.
3. Click **Run (Shift + F10)** on an Android Emulator or connected physical device.

---

## 📑 API Endpoints Summary

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Register a new user |
| `POST` | `/api/auth/login` | Authenticate user & return JWT token |
| `GET` | `/api/transactions` | Retrieve all user transactions |
| `POST` | `/api/transactions` | Create a new transaction |
| `GET` | `/api/transactions/summary` | Get total income, expense, balance |
| `GET` | `/api/transactions/charts/monthly` | Get 6-month continuous timeline data |
| `GET` | `/api/friends` | Get friends & aggregated net balances |
| `POST` | `/api/friends` | Add a new friend |
| `POST` | `/api/debts` | Add a debt or split bill record |
| `PUT` | `/api/debts/{id}/settle` | Mark debt as settled |

---

## 📜 License
Distributed under the **MIT License**. See `LICENSE` for more information.
