# UniVerse

A Java-based Android communication app, allowing students and teachers to create profiles, discover each other, exchange real-time messages, and receive live notices from an administrator.

Built in **Android Studio with Java**, using **Firebase Realtime Database** for real-time chat, notices, and cloud-synchronized profile data.

The app appears in the Android app drawer as **UniVerse** with a custom app icon and splash-screen branding.

## 📱 Download

**[Download the latest Android APK](../../releases/latest)**

Download the latest release and install the APK directly on an Android device.

## ✨ Features

### 👨‍💼 Admin

* Admin login and dashboard, protected by Firebase Authentication
* Add teacher and student accounts and profiles from the Admin Panel
* Publish notices that appear in real time on users' home screens
* Add teacher profiles
* Add student profiles
* Set department, designation/semester, full name, email, user ID, and initial password
* Notices and messages cannot be edited or deleted after they are created
* Profiles cannot be deleted, but the name and bio can be updated by the owner

### 🎓 Students & Teachers

* Log in with email and password from any device through Firebase Authentication
* Accounts are created by the admin from the Add Info form in the Admin Panel, not by self sign-up
* Search teachers by department and designation
* Search students by department and semester
* View user profiles
* Start real-time conversations
* Change password or change display name independently, each behind a dedicated screen
* A notification box on the dashboard shows who has texted you

### 💬 Communication

* Real-time one-to-one messaging. Only the two people in a chat can send its messages. Admins can read chat messages for analytics
* Live Firebase synchronization
* Messages remain available across devices through Firebase
* Chat updates automatically when new messages arrive

### 🎨 App Experience

* UniVerse-branded splash screen
* Notice board on the main menu shows the 3 most recent notices, newest first
* Global dark-mode toggle available throughout the app
* Custom launcher icon
* Screens resize above the keyboard automatically, so the field being typed into always stays visible
* Developer contact page with social links

## 🛠️ Tech Stack

* **Language:** Java
* **IDE:** Android Studio
* **Database:** Firebase Realtime Database
* **Accounts:** Firebase Authentication (email and password)
* **Local Storage:** Android SharedPreferences
* **Build System:** Gradle
* **UI:** Android XML layouts and standard Android UI components

### Data Architecture

Firebase Authentication is used for:

* Student, teacher and admin accounts
* Passwords (the app and the database never store them)

Firebase Realtime Database is used for:

* Notices
* Chat messages
* Profiles (student and teacher)
* Admin rights (`admins` node)
* Message notifications

Android `SharedPreferences` caches profile and notice data for fast display. No password is saved there.

## 🚀 Getting Started

### 1. Clone the repository

```bash
git clone https://github.com/Md-Manam-Khan/UniVerse.git
cd UniVerse
```

### 2. Configure Firebase

Create your own Firebase project and enable **Firebase Realtime Database**.

Download your project's `google-services.json` file and place it here:

```text
app/google-services.json
```

A template is included in the repository:

```text
app/google-services.json.example
```

The real `google-services.json` file is intentionally excluded from version control.

Turn on **Email/Password** sign-in in **Firebase Authentication → Sign-in method**.

Open **Firebase Realtime Database → Rules** and paste the rules from `database.rules.json` in the project root, then publish them.

After that, create the accounts and the admin (see **Accounts and Admin** below).

### 3. Open the project

Open the project in **Android Studio** and allow Gradle to sync.

### 4. Run the application

Run the application on an Android emulator or a physical Android device.

## 🔐 Accounts and Admin

There are no default accounts in this project. The app has no sign-up screen. The admin creates every student and teacher account from the Add Info form in the app.

### Admin setup

1. In the Firebase console, open **Authentication → Sign-in method** and turn on **Email/Password**.
2. Open **Authentication → Users** and click **Add user**. Enter the admin email and a strong password. Click **Add user**.
3. Copy the **User UID** of the new user.
4. Open **Realtime Database → Data** and create a node named `admins`. Inside it, add a child with the UID as the name and the Boolean value `true`.
5. Open **Realtime Database → Data** and delete the old `admin` node and any old test profile or notice that came from the name-and-password version.

Now the admin can log in with **Admin Login** using that email and password.

### Adding a student or teacher

1. In the app, log in as admin and open **Add Info**.
2. Choose the type (Teacher or Student), department, designation or semester, full name, email, user ID, and initial password.
3. Click **Enter**. The app creates the account and saves the profile.
4. Give the person their user ID and password. They log in with **Student Login** or **Teacher Login**.

To remove a person, delete the user in **Authentication → Users** and delete the profile node in **Realtime Database → Data**.

To change the admin password, use **Authentication → Users** in the console, open the user menu and click **Reset password** or **Change password**.

## ⚠️ Security Notes

This project was developed as a university coursework project. These protections are now in place:

* Login uses Firebase Authentication (email and password). Firebase stores the passwords, and the app and database never store them
* The app has no sign-up. The admin creates every account in the Firebase console
* Every database read and write is checked against the signed-in user
* A profile belongs to one user ID. Only that user can change it, and an admin can add profiles. Nobody can delete a profile
* Only an account listed in the `admins` node can send notices
* Only the two people in a conversation can send its messages, and a message must come from the signed-in user. Admins can read chat messages for analytics
* A name change, a profile change and a password change need the current password first
* A new password must be 8 to 128 characters, and Firebase rate-limits login attempts
* Input length limits protect the database, and release builds are minified
* Notices and messages can only be created, not edited or deleted
* The app shows a success message only after the server accepts the write
* Each message stores the sender's user ID, so a name change does not break the chat view
* The admin list can be changed only from the Firebase console, not from the app
* Android backup and device transfer are disabled for the app data

The remaining limitations are:

* Notices are public to read, so the home screen works before login. Do not post private data in a notice
* Every signed-in user can read all profiles, because the search needs them. Do not store private data in a profile
* Accounts and passwords are managed in the Firebase console. There is no self sign-up, password reset email or account deletion in the app
* The project uses the Firebase client SDK only. Managing accounts from inside the app needs Firebase Cloud Functions or the Admin SDK

A production system would add a server for account management and more checks.

## 🏫 Departments

The current application supports:

* CSE
* ME
* EEE
* CE
* English
* BBA

## 🎓 Academic Context

This project was developed as a sessional project for the **Object Oriented Programming Sessional** course at **BAUST**, Level 2, Term 2.

The project was designed and developed as an Android-based communication application for interaction between students and teachers.

AI tools were used during development as supporting tools:

* **Cursor AI** was used to fix Java bugs.
* **Claude** was used to identify security bugs.
* **Freebuff** was used to implement authentication.
* **ChatGPT** and **GROK** were also used with the above tools to find out which updates to do next.

The final application structure, features, UI/UX decisions, and project direction were developed as part of the project work.

## 👨‍💻 Author

**Md. Manam Khan**

GitHub: [Md-Manam-Khan](https://github.com/Md-Manam-Khan)

## 📄 License

**Copyright © 2026 Md. Manam Khan. All rights reserved.**

This project was created for educational purposes as part of university coursework. This project is publicly available for viewing and educational reference purposes only.

No permission is granted to copy, modify, distribute, reproduce, publish, sublicense, or use this source code or substantial portions of it for personal, commercial, academic, or other projects without explicit written permission from the author.

The repository's public availability on GitHub does not grant a license to reuse the source code.
