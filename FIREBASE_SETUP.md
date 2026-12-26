# Quzzy — Firebase Setup Guide

The project is pre-configured to compile cleanly before Firebase is linked.
In `app/build.gradle.kts`, the `com.google.gms.google-services` plugin is automatically applied once `app/google-services.json` is added.

## 1. Create or Select a Firebase Project
1. Go to the [Firebase Console](https://console.firebase.google.com/).
2. Create a new project (e.g., `Quzzy`) or select an existing one.
3. Add an **Android app** with package name:
   ```
   com.practice.quzzy
   ```
4. Download `google-services.json` and place it at:
   ```
   Quzzy/app/google-services.json
   ```
5. Sync Gradle in Android Studio (`File → Sync Project with Gradle Files`) and rebuild.

## 2. Enable Authentication
1. In Firebase Console, open **Build → Authentication → Sign-in method**.
2. Enable **Email/Password**.

## 3. Create Cloud Firestore Database
1. Open **Build → Firestore Database → Create database**.
2. Select your region and start in **production mode**.
3. Copy the rules from [`firestore.rules`](firestore.rules) into **Firestore → Rules** and click **Publish**.

### Required Composite Index (for User quiz list)
When querying published quizzes ordered by `createdAt` descending, Firestore will prompt you with a one-click link in Logcat to create the composite index:
- Collection: `quizzes`
- Fields: `isPublished` (Ascending), `createdAt` (Descending)

And for user attempts history:
- Collection: `attempts`
- Fields: `userId` (Ascending), `submittedAt` (Descending)

## 4. Provision Your First Admin Account
Regular users register inside the app (always assigned `role: "USER"`).
To create an Admin account securely:
1. Open **Authentication → Users → Add user** and create the admin email & password. Copy the generated **UID**.
2. Open **Firestore Database → Start collection → `users`**.
3. Create a document with **Document ID = `<ADMIN_UID>`** and fields:
   - `name` (string): e.g. `"Admin"`
   - `email` (string): same email as in Authentication
   - `role` (string): `"ADMIN"`
   - `createdAt` (number): current epoch millis (e.g. `1700000000000`)

Now you can select **Admin** on the login screen and sign in with those credentials.

## Firestore Data Schema
- `users/{uid}` — `{ name, email, role ("ADMIN" | "USER"), createdAt }`
- `quizzes/{quizId}` — `{ title, description, category, durationMinutes, createdBy, questionCount, isPublished, createdAt }`
  - `questions/{questionId}` — `{ quizId, text, options[], correctOptionIndex, orderIndex }`
- `attempts/{attemptId}` — `{ quizId, quizTitle, userId, userName, score, totalQuestions, submittedAt }`

## Optional: Using Firebase CLI
If you install Node.js, you can manage Firebase from the terminal using:
```bash
npx -y firebase-tools@latest login
npx -y firebase-tools@latest deploy --only firestore:rules
```
