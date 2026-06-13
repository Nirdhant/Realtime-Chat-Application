<h1 align="center">Chat - Real-Time Messaging App</h1>

<p align="center">
  <img src="https://skillicons.dev/icons?i=kotlin,androidstudio,firebase,materialui" />
</p>

---

## 📌 Overview

**Chat** is a real-time messaging application. Built using Clean Architecture and MVI design patterns, it combines Firebase Authentication for user sessions, Firebase Realtime Database for instant messaging, Supabase Storage for image attachments and a Supabase Edge Function to handle FCM push notifications.

---

## ✨ Key Features

* 💬 **Real-Time Chatting**: Send and receive text messages instantly using Firebase Realtime Database.
* 🖼️ **Image Attachments**: Upload and share images in chat threads using Supabase Storage.
* 🔔 **Push Notifications**: Receive alerts for new messages using Firebase Cloud Messaging (FCM) and Retrofit API requests.
* 🔐 **Secure Accounts**: Sign up and log in securely using Firebase Authentication.

---

## 🛠️ Tech Stack & Architecture

* **Architecture**: **Clean Architecture + MVI** (Model-View-Intent) design pattern.
* **Dependency Injection**: **Dagger Hilt** (manages app dependencies).
* **Real-Time Database**: **Firebase Realtime Database** (handles instant message synchronization).
* **Cloud Storage**: **Supabase Storage & Ktor** (uploads and hosts shared chat images).
* **User Authentication**: **Firebase Authentication** (handles sign-in and sign-up).
* **Networking**: **Retrofit** (sends message notifications via cloud APIs).
* **UI Design**: **Jetpack Compose & Material 3** (creates a modern, responsive interface).

---

## 🧠 How It Works: Real-Time Sync & Uploads

### 1. MVI Architecture (Unidirectional Data Flow)
* **Intent (UI Events)**: User actions (like typing text, opening attachments or sending images) are captured as UI Events and sent to the ViewModel.
* **State**: The ViewModel handles these events, updates the single screen State object (`ChatState`) and exposes it to the UI.
* **View**: The Compose screen listens to the State changes to render text inputs, progress indicators and messages.

### 2. Messaging & Media Uploads
* **Sending Text**: When a message is sent, the app pushes the text data to a specific Firebase Realtime Database path (`messages/channelId`) which triggers an instant UI update for all active users.
* **Sending Images**: When you attach an image the app reads the file's bytes, uploads them to the `ChatImage` bucket on Supabase Storage using Ktor, obtains the public image URL and writes a new image message to the Firebase Realtime Database.

---

## 🔐 Setup & Configurations

To run the project locally, you need to configure your backend services:

1. **Firebase Configuration**:
   * Create a Firebase Project in the Firebase Console.
   * Add an Android App and download the `google-services.json` file.
   * Place the `google-services.json` file inside your project's `app/` directory.
   * Enable **Email/Password Authentication** and **Realtime Database** in the Firebase Console.
2. **Supabase Storage**:
   * Create a Supabase project.
   * Go to the Storage section and create a public bucket named `ChatImage` to store uploaded attachments.
