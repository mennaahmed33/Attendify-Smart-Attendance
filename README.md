# Attendify – Smart Attendance System

Attendify is an Android application designed to make student attendance tracking easier and more organized. It uses QR code technology to record attendance and provides separate features for students, doctors, and administrators.

## Features

### Student
- Create an account and log in.
- View enrolled courses.
- Scan QR codes to record attendance.
- Track attendance progress.
- View personal profile information.

### Doctor
- View assigned courses.
- Generate QR codes for attendance sessions.
- Start and end attendance sessions.
- View attendance records for students.

### Admin
- Manage users and their roles.
- Add and manage courses.
- Enroll students in courses.
- Assign doctors to courses.

## Technologies Used

- Kotlin
- Jetpack Compose
- Firebase Authentication
- Cloud Firestore
- CameraX
- Google ML Kit Barcode Scanning
- ZXing QR Code Generation
- Android Studio
- Gradle

## How It Works

1. Users log in according to their assigned roles.
2. Doctors select a course and create an attendance session.
3. The application generates a QR code for that session.
4. Students scan the QR code using the application.
5. Attendance records are stored in Cloud Firestore.
6. Doctors can view the recorded attendance.

## Installation

1. Clone this repository.
2. Open the project in Android Studio.
3. Create or select a Firebase project.
4. Add your Firebase configuration file (`google-services.json`) inside the `app` directory.
5. Sync the Gradle files.
6. Run the application on an Android device or emulator.

## Project Purpose

Attendify was developed as a Mobile Application Development project to apply Android development concepts and Firebase integration in a practical attendance management system.
## Screenshots

### Login Screen
![Login Screen](screenshots/login.png)

### Student Home Screen
![Student Home Screen](screenshots/student-home.png)

### Profile Screen
![Profile Screen](screenshots/profile.png)

### Admin Dashboard
![Admin Dashboard](screenshots/admin-dashboard.png)

### Attendance Screen
![Attendance Screen](screenshots/attendance.png)

### Doctor Home Screen
![Doctor Home Screen](screenshots/doctor-home.png)
