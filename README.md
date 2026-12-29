# Quzzy 🧠📱

**Quzzy** is a modern, feature-rich Android quiz and assessment application built with **Jetpack Compose**, **Clean Architecture**, **Kotlin Coroutines & Flow**, **Hilt Dependency Injection**, and **Firebase** (Authentication & Cloud Firestore).

---

## ✨ Features

### 👤 User Features
- **Authentication**: Secure sign-up/sign-in via Email/Password and **Google Sign-In** (powered by Android Credential Manager).
- **Interactive Quiz Player**: Smooth, timer-enabled quiz-taking experience with real-time progress tracking, option selection, and shift management.
- **Quiz Discovery**: Browse available published quizzes categorized by subject and duration.
- **Attempt History & Review**: Detailed review of past quiz attempts, scores, correct/incorrect breakdown, and performance analytics.
- **Issue Reporting**: Report ambiguous or incorrect questions directly during review.

### 🛠️ Admin Features
- **Admin Dashboard**: Comprehensive overview of created quizzes, total attempts, and student statistics.
- **Quiz Editor**: Create, edit, publish, and delete quizzes with custom time limits and categories.
- **Question Management**: Add, update, and manage multiple-choice questions with correct answers.
- **Results & Analytics**: Inspect individual student quiz attempts, scores, and shift details.
- **Report Moderation**: Review and resolve user-submitted question reports.

---

## 🏗️ Architecture & Tech Stack

Quzzy follows **Clean Architecture** principles separating code into three distinct layers:
1. **Data Layer**: Repositories, Firestore data sources, DTOs, and mappers.
2. **Domain Layer**: Business logic, domain models, repository interfaces, and use cases.
3. **Presentation Layer**: Jetpack Compose UIs, ViewModels, and UI state management.

### Tech Stack & Libraries
- **UI Toolkit**: [Jetpack Compose](https://developer.android.com/jetpack/compose) with Material 3 design and dynamic theming.
- **Architecture Components**: ViewModel, StateFlow, Navigation Compose.
- **Dependency Injection**: [Hilt (Dagger)](https://dagger.dev/hilt/).
- **Asynchronous Processing**: Kotlin Coroutines & Flow (`kotlinx-coroutines-play-services`).
- **Backend & Database**: Firebase Auth & Cloud Firestore.
- **Authentication**: AndroidX Credential Manager & Google ID.
- **Build System**: Gradle with Kotlin DSL (`build.gradle.kts`).

---

## 📂 Project Structure

```
com.practice.quzzy/
├── core/                # Common utilities, dispatchers, formatters, theme preferences
├── data/                # Data sources, DTOs, mappers, repository implementations
├── di/                  # Hilt modules (Coroutines, Firebase, Repositories)
├── domain/              # Domain models, repository interfaces, and use cases
├── presentation/        # Jetpack Compose UI screens, ViewModels, and navigation
│   ├── admin/           # Admin dashboard, quiz editor, question management, results
│   ├── auth/            # Login & Register screens and ViewModels
│   ├── components/      # Reusable UI components & animations
│   ├── navigation/      # NavHost and screen routes
│   ├── review/          # Attempt review screen
│   └── user/            # User home, quiz player screens and ViewModels
└── ui/theme/            # Material 3 colors, typography, and theme
```

---

## 🚀 Getting Started & Firebase Setup

### Prerequisites
- Android Studio (Koala / Jellyfish or newer recommended)
- JDK 11 or higher
- Android SDK (Compile SDK 37, Min SDK 26+)

### 1. Clone the Repository & Checkout Branch
```bash
git clone https://github.com/Omkar0746/Quzzy.git
cd Quzzy
git checkout soliteck-devOmkar
```

### 2. Configure Firebase
1. Go to the [Firebase Console](https://console.firebase.google.com/).
2. Create or select a Firebase project named `Quzzy`.
3. Add an **Android app** with package name: `com.practice.quzzy`.
4. Download `google-services.json` and place it in the project root:
   ```
   Quzzy/app/google-services.json
   ```
5. Enable **Email/Password** and **Google** authentication in Firebase Auth.
6. Create a **Cloud Firestore** database in production mode.

### 3. Provision an Admin Account
To access admin features:
1. Create a user via the app registration or Firebase Console Authentication tab.
2. Copy the user's **UID**.
3. In Cloud Firestore, create a document in the `users` collection with Document ID = `<UID>` and fields:
   - `name` (string): `"Admin"`
   - `email` (string): Your admin email
   - `role` (string): `"ADMIN"`
   - `createdAt` (number): Current epoch timestamp

### 4. Build and Run
Sync Gradle in Android Studio (`File → Sync Project with Gradle Files`) and run the app on an emulator or physical device.

---

## 📜 Branching Strategy
Development is actively managed on the **`soliteck-devOmkar`** branch.

---

## 📄 License
This project is licensed under the MIT License.
