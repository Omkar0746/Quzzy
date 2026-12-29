# Quzzy 🧠📱

## What is the Project?
**Quzzy** is a modern, feature-rich Android quiz and assessment application designed for seamless interactive learning and exam management. It supports role-based functionality for both regular users (students/participants) and administrators (educators/creators). 

- **For Users**: Browse quizzes, take timed assessments, review past attempt histories, and report questions.
- **For Admins**: Comprehensive dashboards to create/edit quizzes, manage questions, analyze participant scores, and moderate reports.

## Why was it Built?
Quzzy was built to provide a robust, scalable, and production-ready template for Android applications requiring:
- Real-time cloud synchronization via Firebase.
- Clean Architecture separation of concerns (Data, Domain, Presentation layers).
- Modern declarative UI using Jetpack Compose and Material 3.
- Secure authentication handling Email/Password and Google Sign-In via Credential Manager.

## Tech Stack
- **Language**: Kotlin
- **UI Toolkit**: Jetpack Compose & Material 3
- **Architecture**: Clean Architecture (MVVM + Unidirectional Data Flow)
- **Dependency Injection**: Hilt (Dagger)
- **Asynchronous Operations**: Kotlin Coroutines & Flow
- **Backend & Database**: Firebase Authentication & Cloud Firestore
- **Authentication**: AndroidX Credential Manager & Google ID
