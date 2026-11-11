# 🔥 Firebase Setup — UniMeal

This document explains how to create and configure your Firebase project for UniMeal.

---

## 1. Create a Firebase Project

1. Go to [https://console.firebase.google.com](https://console.firebase.google.com)
2. Click **Add project** → Enter name: `UniMeal-Nabeul`
3. Disable Google Analytics (optional for this project) → **Create project**

---

## 2. Register the Android App

1. In the Firebase console, click the **Android** icon to add an app.
2. Enter the package name exactly: `com.unimeal.nabeul`
3. Enter a nickname: `UniMeal Android`
4. Click **Register app**
5. Download `google-services.json`
6. Place it at:

```
android-app/app/google-services.json
```

> ⚠️ **Never commit `google-services.json` to a public repository.** Add it to `.gitignore`.

---

## 3. Enable Firebase Authentication

1. In Firebase Console → **Authentication** → **Get started**
2. Under **Sign-in method**, enable **Email/Password**
3. Save

---

## 4. Create Cloud Firestore Database

1. Firebase Console → **Firestore Database** → **Create database**
2. Choose **Start in production mode** (you will deploy security rules next)
3. Select a region close to Tunisia (e.g., `europe-west3` — Frankfurt)
4. Click **Enable**

---

## 5. Deploy Security Rules

Copy the contents of `firebase/firestore.rules` and paste them into:

**Firebase Console → Firestore Database → Rules → Edit rules → Publish**

Or use the Firebase CLI:
```bash
npm install -g firebase-tools
firebase login
firebase init firestore   # select your project
firebase deploy --only firestore:rules
```

---

## 6. Deploy Composite Indexes

The `firebase/firestore.indexes.json` file defines the composite indexes needed for filtering and sorting queries.

Deploy via Firebase CLI:
```bash
firebase deploy --only firestore:indexes
```

Or create them manually in **Firestore → Indexes → Composite → Add index**.

---

## 7. Enable Firebase Storage

1. Firebase Console → **Storage** → **Get started**
2. Start in production mode
3. Choose the same region as Firestore
4. Add these Storage security rules:

```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /dish_images/{imageId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null &&
                      firestore.get(/databases/(default)/documents/users/$(request.auth.uid)).data.role == 'admin';
    }
    match /profile_images/{userId}/{imageId} {
      allow read: if request.auth != null;
      allow write: if request.auth.uid == userId;
    }
  }
}
```

---

## 8. Create the First Administrator Account

The admin role **cannot** be self-registered through the app — it must be set manually.

**Step 1:** Create the user in Firebase Auth:
- Firebase Console → Authentication → Users → **Add user**
- Email: `admin@ru-nabeul.tn`
- Password: (choose a strong password)
- Copy the generated **UID**

**Step 2:** Create the Firestore document:
- Firestore → `users` collection → **Add document**
- Document ID: (paste the UID from Step 1)
- Fields:

| Field | Type | Value |
|-------|------|-------|
| `uid` | string | (same UID) |
| `fullName` | string | `Administrateur RU Nabeul` |
| `email` | string | `admin@ru-nabeul.tn` |
| `studentId` | string | `ADMIN-001` |
| `role` | string | `admin` |
| `isActive` | boolean | `true` |
| `createdAt` | timestamp | (now) |
| `profileImageUrl` | string | `` |

---

## 9. Enable Cloud Messaging (Optional)

For push notifications:
1. Firebase Console → **Cloud Messaging**
2. No additional setup needed in the console
3. FCM is already configured in `AndroidManifest.xml` and `UniMealMessagingService.java`

---

## 10. Firestore Data Structure

```
firestore/
├── users/
│   └── {uid}/
│       ├── uid: string
│       ├── fullName: string
│       ├── email: string
│       ├── studentId: string
│       ├── role: "student" | "admin"
│       ├── isActive: boolean
│       ├── createdAt: timestamp
│       └── profileImageUrl: string
│
├── menus/
│   └── {menuId}/
│       ├── id: string
│       ├── name: string
│       ├── date: string (yyyy-MM-dd)
│       ├── mealService: "déjeuner" | "dîner"
│       ├── starter: string
│       ├── mainCourse: string
│       ├── sideDish: string
│       ├── dessert: string
│       ├── description: string
│       ├── capacity: number
│       ├── reservedCount: number
│       ├── status: "published" | "draft"
│       ├── imageUrl: string
│       └── createdAt: timestamp
│
├── reservations/
│   └── {reservationId}/
│       ├── id: string
│       ├── studentId: string (uid)
│       ├── studentName: string
│       ├── menuId: string
│       ├── date: string (yyyy-MM-dd)
│       ├── mealService: string
│       ├── status: "confirmée"|"annulée"|"récupérée"|"non présentée"
│       ├── qrCodeId: string (UUID)
│       ├── qrUsed: boolean
│       └── createdAt: timestamp
│
├── meal_collections/
│   └── {id}/
│       ├── reservationId: string
│       ├── studentId: string
│       ├── date: string
│       ├── mealService: string
│       └── collectedAt: timestamp
│
├── feedback/
│   └── {feedbackId}/
│       ├── id: string
│       ├── studentId: string
│       ├── studentName: string
│       ├── rating: number (1–5)
│       ├── category: string
│       ├── comment: string
│       └── createdAt: timestamp
│
├── announcements/
│   └── {announcementId}/
│       ├── id: string
│       ├── title: string
│       ├── body: string
│       ├── isActive: boolean
│       └── createdAt: timestamp
│
├── predictions/
│   └── {predictionId}/
│       ├── id: string
│       ├── predictionDate: string
│       ├── mealService: string
│       ├── predictedMeals: number
│       ├── totalCapacity: number
│       ├── modelName: string
│       ├── dataSource: string
│       └── createdAt: timestamp
│
└── restaurant_settings/
    └── settings/
        ├── restaurantName: string
        ├── lunchService: string
        ├── dinnerService: string
        ├── lunchCapacity: number
        ├── dinnerCapacity: number
        ├── cancellationDeadlineHours: number
        ├── openingHours: string
        └── updatedAt: timestamp
```

---

## 11. Important Notes

- The `google-services.json` file must be placed at `android-app/app/google-services.json` **before building the app**.
- The Firebase project must have **Firestore**, **Authentication** (Email/Password), and **Storage** enabled.
- Composite indexes take a few minutes to build after deployment — queries may fail until they are ready.
- The `restaurant_settings` collection requires at least one document with ID `settings` for the app to function correctly. You can create it via **AdminSettingsActivity** after logging in as admin.
