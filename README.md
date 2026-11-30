GoBook

<p align="center">
  <strong>A shared financial space for you and your family.</strong>
  <br />
  Track money. Stay organized. Grow together.
</p><p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white" />
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white" />
  <img src="https://img.shields.io/badge/Backend-Firebase-FFCA28?logo=firebase&logoColor=black" />
  <img src="https://img.shields.io/badge/Status-Active%20Development-blue" />
</p>---

Overview

## 📸 Screenshots

| Dashboard | Analytics |
|:---:|:---:|
| ![Dashboard](gobook_promo_dashboard.jpg) | ![Photo Summary](screenshots/gobook_promo_analytics.jpg) |

| Family Sync | Icons |
|:---:|:---:|
| ![Family](screenshots/gobook_promo_family_goals.jpg) | ![Transactions](screenshots/gobook_promo_custom_icons.jpg) |

GoBook is a modern Android finance management application designed for both personal budgeting and family financial collaboration.

Unlike traditional expense trackers, GoBook brings shared financial management into the experience. Users can manage their own finances or create a shared family ledger where members can track income, expenses, and financial progress together.

Built with Kotlin, Jetpack Compose, and Firebase, GoBook aims to make everyday money management more intuitive, connected, and accessible.

Features

👨‍👩‍👧‍👦 Family Finance & Synchronization

- Shared family financial ledgers.
- Family member management.
- Invite-code-based family joining.
- Cloud synchronization through Firestore.
- Shared visibility of financial activities.

💰 Income & Expense Management

- Record income and expenses.
- Organize financial transactions.
- Add descriptions and transaction details.
- Attach images and receipts to transactions.
- Maintain a history of financial activity.

📊 Financial Analytics

- Financial overview and statistics.
- Income and expense analysis.
- Visual financial charts.
- Better insight into spending habits.

🎯 Budgeting & Savings

- Monthly budgeting.
- Custom spending categories.
- Savings goals.
- Track financial progress.

🌍 Multi-Currency Support

- Manage finances with multiple currencies.
- Designed for flexible financial tracking.

☁️ Cloud Infrastructure

- Firebase Authentication.
- Cloud Firestore integration.
- Shared ledger data synchronization.
- Firestore security rules.

🎨 User Experience

- Modern Jetpack Compose interface.
- Material 3 components.
- Premium visual design.
- Intuitive navigation.
- Built specifically for Android.

---

Tech Stack

Technology| Purpose
Kotlin| Primary programming language
Jetpack Compose| UI development
Material 3| Design system
Firebase Authentication| User authentication
Cloud Firestore| Cloud database and synchronization
Kotlin Serialization| Data serialization
Kotlin Coroutines| Asynchronous operations
Android Gradle Plugin| Android build system

---

Architecture & Infrastructure

GoBook uses Firebase as its cloud infrastructure.

The application integrates authentication and Firestore to support personal and shared family financial data.

The repository also includes Firestore security rules and database-related tests.

---

Requirements

Requirement| Version
Android| 8.0 (API 26) or higher
Kotlin| Project-configured version
Android SDK| API 36
Gradle| Project Gradle Wrapper

---

Installation

Download APK

1. Visit the repository's "Releases" (https://github.com/alucardcouple-droid/MoneyTracker-APP/releases).
2. Download an available APK release.
3. Install it on your Android device.
4. Open GoBook and sign in.

Build from Source

Clone the repository:

git clone https://github.com/alucardcouple-droid/MoneyTracker-APP.git

Navigate into the project:

cd MoneyTracker-APP

Build the debug APK:

./gradlew assembleDebug

On Windows:

.\gradlew.bat assembleDebug

The generated APK will be located in:

app/build/outputs/apk/debug/

Firebase Configuration: A valid Firebase project configuration is required to use cloud authentication and Firestore functionality.

---

Project Structure

GoBook/
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           └── AndroidManifest.xml
├── gradle/
├── firestore.rules
├── firestore.test.js
├── firebase.json
├── firebase-blueprint.json
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties

---

Development Status

GoBook is under active development.

The project is being continuously refined, with ongoing improvements to its interface, functionality, performance, and overall user experience.

Roadmap

- [x] Android application implementation
- [x] Income and expense tracking
- [x] Family ledger synchronization
- [x] Transaction image attachments
- [x] Firebase integration
- [x] Monthly budgeting
- [x] Savings goals
- [x] Financial analytics
- [x] Multi-currency support
- [ ] Further UI/UX improvements
- [ ] Additional financial tools
- [ ] Continued performance optimization

---

Contributing

Suggestions, bug reports, and feature requests are welcome.

If you encounter an issue or have an idea that could improve GoBook, feel free to open an issue or submit a pull request.

Acknowledgements

GoBook originated from the RyVZ7 MoneyTracker project and is being adapted and developed into an installable Android application.

License

No license has been specified yet. All rights reserved by default.

---

<p align="center">
  <strong>GoBook</strong>
  <br />
  Your finances. Your family. Your future.
  <br /><br />
  Made with ❤️
</p>
