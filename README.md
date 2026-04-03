# Finance Tracker

A modern, simple, and intuitive Android application for tracking daily expenses and managing budgets. Built entirely with Kotlin and Jetpack Compose.

## 🚀 Features

- **Dashboard**: Get an overview of your financial health at a glance.
- **Add Expense**: Easily record your daily expenses with categorized inputs and payment modes.
- **Budget Management**: Set, track, and manage your budgets.
- **Expense History**: View a complete list of past expenses.
- **Insights**: Analyze your spending patterns.

## 🛠 Tech Stack

- **Language**: [Kotlin](https://kotlinlang.org/)
- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) for a declarative UI setup.
- **Architecture**: MVVM (Model-View-ViewModel) approach (extrapolated from Repository patterns).
- **Local Storage**: [Room Database](https://developer.android.com/training/data-storage/room) for persistent, offline data storage.
- **Asynchronous Programming**: Kotlin Coroutines.
- **Navigation**: Navigation Compose.

## 📁 Project Structure

- `data`: Contains all data-related components such as Room Database definition, Entities (`Expense`, `Budget`, `Category`, `PaymentMode`), DAOs, and Repositories (`BudgetRepository`, `ExpenseRepository`).
- `ui`: Contains the UI components and Jetpack Compose screens including `dashboard`, `expenses`, `budget`, `addexpense`, `insights`, theme definitions, and application navigation.

## 🏃 Getting Started

### Prerequisites
- [Android Studio](https://developer.android.com/studio) (Latest version recommended)
- Minimum SDK: Android 7.0 (API level 24)
- Target SDK: API level 36

### Installation

1. Clone or download the repository.
2. Open the project in **Android Studio**.
3. Let Gradle sync naturally.
4. Set up an emulator or connect a physical Android device.
5. Click the **Run** button to build and launch the application.
