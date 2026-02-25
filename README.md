# 🧏 DeafHelp – Assistive Android Application

DeafHelp is an Android application designed to assist hearing-impaired individuals through real-time detection, communication support, and intelligent alert mechanisms. The application integrates mobile hardware capabilities with cloud-based backend services to deliver reliable and scalable functionality.

---

## 🚀 Features

* 🔊 **Ambulance Sound Detection**

  * Detects emergency vehicle sirens using microphone input
  * Sends real-time alerts to the user

* 🤟 **Indian Sign Language to Text Converter**

  * Live camera-based gesture capture
  * Gesture recognition via ML model
  * Converts recognized sign to readable text

* 🗣️ **Speech to Indian Sign Language**

  * Converts voice input into ISL representation

* 💬 AI Chatbot Support

  * Assists users with queries
  * Provides accessibility guidance

* 🔔 Notification Access & Background Monitoring

  * Continuous monitoring with foreground service
  * Designed for 24×7 operation

---

## 🏗️ Tech Stack

### 📱 Frontend (Android)

* Java
* Android Studio
* XML Layouts
* Material Design Components

### 🔧 Backend

* Java-based backend logic
* REST API integration
* Firebase Authentication
* Firebase Realtime Database / Firestore

### ☁️ Database

* Firebase (Cloud-based NoSQL database)

### 🤖 Machine Learning

* DETR-based gesture recognition model
* Real-time camera frame processing

---

## 📂 Project Architecture

```
Android App (Java)
        │
        ├── Camera / Microphone Input
        │
        ├── REST API Calls
        │
        ▼
Backend (Java Services)
        │
        ├── ML Model Processing
        ├── Business Logic
        └── Firebase Integration
                │
                └── Cloud Database
```

---

## 🔐 Authentication

* Firebase Email/Password Authentication
* Secure user session handling
* Role-based access ready for extension

---

## 📦 Installation Guide

### 1️⃣ Clone the Repository

```bash
git clone https://github.com/your-username/deafhelp.git
```

### 2️⃣ Open in Android Studio

* Open Android Studio
* Select "Open Existing Project"
* Sync Gradle

### 3️⃣ Configure Firebase

* Add `google-services.json`
* Enable:

  * Authentication
  * Realtime Database / Firestore
  * Cloud Messaging (if used)

### 4️⃣ Run on Device

* Use a physical device (recommended for mic + camera)
* Grant all required permissions

---

## 🔑 Permissions Used

* Microphone Access
* Camera Access
* Notification Access
* Internet Access
* Foreground Service

---

## 📊 Future Enhancements

* Edge ML model optimization (on-device inference)
* Multi-language support
* Offline gesture detection
* Performance optimization for low-end devices
* Accessibility UI improvements

---

## 🎯 Target Users

* Hearing-impaired individuals
* Educational institutions
* Emergency assistance environments
* Inclusive communication systems

---

## 👨‍💻 Author

**Akshat Andhale**
B.E. Information Technology

---

## 📄 License

This project is developed for educational and research purposes.

---
Tell me which audience you want to impress.
