# Firebase Integration Guide for MusicFlow

MusicFlow is built offline-first using **Room Database** and **DataStore**, with a clean `CloudSyncBackend` abstraction in `com.example.data.repository.MusicRepository` so you can enable optional Firebase Authentication, Cloud Firestore sync, and Firebase Storage when ready.

## 1. Create & Register Your Firebase Project

1. Open the [Firebase Console](https://console.firebase.google.com/) and create a project.
2. Add an Android app with package name `com.aistudio.musicflow.vkpqzm`.
3. Add your debug and release SHA-1 / SHA-256 signing fingerprints in **Project Settings -> Your Apps**.
4. Download `google-services.json` and place it in `app/google-services.json`.

## 2. Enable Firebase Products in the Console

- **Authentication**: Enable **Google** and **Email/Password** sign-in providers under **Build -> Authentication -> Sign-in method**.
- **Cloud Firestore**: Create a Firestore database and configure per-user security rules so users can only read and write `/users/{userId}/playlists` and `/users/{userId}/favorites` when `request.auth != null && request.auth.uid == userId`.
- **Firebase Storage** (optional, for user-uploaded audio/playlist covers): Enable Storage and restrict `/users/{userId}/**` to `request.auth != null && request.auth.uid == userId`.

## 3. Enable Dependencies in `app/build.gradle.kts`

Uncomment the Firebase BoM, Auth, Firestore, and Credential Manager lines already prepared in `app/build.gradle.kts`:

```kotlin
implementation(platform(libs.firebase.bom))
implementation(libs.firebase.firestore)
implementation(libs.firebase.auth)
implementation(libs.androidx.credentials)
implementation(libs.androidx.credentials.play.services)
implementation(libs.googleid)
```

## 4. Plug In `CloudSyncBackend`

Implement `CloudSyncBackend` using `FirebaseFirestore` to mirror local Room `playlists` and `favoriteTrackIds` to `/users/{uid}/playlists` and `/users/{uid}/favorites`, and pass your implementation into `MusicRepository` inside `MusicFlowApplication.kt`.
