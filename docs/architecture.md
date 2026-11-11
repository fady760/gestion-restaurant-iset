# Architecture Logicielle — UniMeal

Ce document décrit l'architecture technique, les principes de conception et les flux de données de la solution **UniMeal** pour le Restaurant Universitaire de Nabeul.

---

## 1. Principes d'Architecture Globale

UniMeal repose sur une architecture moderne à deux composantes principales :
1. **Une application mobile Android Native (Java + XML)** : interface client pour étudiants et gestionnaires.
2. **Un backend Cloud Hybride** :
   - **Firebase Platform** : Authentification, base de données temps réel Firestore, stockage d'images Cloud Storage et notifications Push FCM.
   - **Service d'Inférence IA (Python FastAPI)** : Microservice d'analyse prédictive hébergeant le modèle d'apprentissage machine.

```mermaid
graph TD
    subgraph "Client Mobile (Android Java)"
        A[Activités & Vues XML] --> B[Adapters RecyclerView]
        A --> C[Repositories Métier]
        C --> D[FirebaseManager Singleton]
    end

    subgraph "Backend Cloud"
        D --> E[(Cloud Firestore)]
        D --> F[Firebase Auth]
        D --> G[Firebase Storage]
        C -.->|Requête HTTP REST| H[FastAPI Microservice]
        H --> I[RandomForestRegressor Model]
    end
```

---

## 2. Organisation Modulaire du Code Android

Le package racine `com.unimeal.nabeul` est structuré selon les standards industriels :

- **`activities/`** :
  - *Flux Commun* : `SplashActivity`, `LoginActivity`, `RegisterActivity`.
  - *Espace Étudiant* : `StudentDashboardActivity`, `MenuActivity`, `MenuDetailActivity`, `ReservationActivity`, `QRCodeActivity`, `ReservationHistoryActivity`, `FeedbackActivity`, `StudentProfileActivity`.
  - *Espace Administrateur* : `AdminDashboardActivity`, `AdminMenuActivity`, `AdminMenuFormActivity`, `AdminReservationActivity`, `QRScannerActivity`, `AdminStudentActivity`, `AdminFeedbackActivity`, `AdminPredictionActivity`, `AdminSettingsActivity`.
- **`adapters/`** : `MenuAdapter`, `ReservationAdapter`, `StudentAdapter`, `FeedbackAdapter`, `AnnouncementAdapter`, `PredictionAdapter`.
- **`models/`** : Objets métiers POJO (`User`, `Menu`, `Reservation`, `Feedback`, `Announcement`, `Prediction`, `RestaurantSettings`).
- **`repositories/`** : Abstraction de la persistance (`UserRepository`, `MenuRepository`, `ReservationRepository`, `FeedbackRepository`, `SettingsRepository`).
- **`firebase/`** : `FirebaseManager` (gestion unifiée des instances Firebase) et `UniMealMessagingService` (FCM).
- **`utils/`** : Utilitaires autonomes (`Constants`, `DateUtils`, `ValidationUtils`, `QRCodeUtils`, `UIUtils`, `PreferencesUtils`).

---

## 3. Sécurité & Contrôle d'Accès Basé sur les Rôles (RBAC)

1. **Séparation Stricte des Rôles** :
   - À l'inscription publique via `RegisterActivity`, le rôle est systématiquement forcé à `"student"`.
   - Seuls les administrateurs configurés manuellement dans Firestore possèdent le rôle `"admin"`.
   - `SplashActivity` lit le rôle directement depuis Firestore et dirige l'utilisateur vers son espace approprié.
2. **Protection des Données (Firestore Rules)** :
   - Un étudiant ne peut lire ni modifier les réservations d'autrui.
   - La création et modification de menus, la consultation de tous les étudiants et la validation QR sont réservées aux comptes administrateurs.
3. **Sécurité QR Code** :
   - Le QR code généré ne contient aucun mot de passe ni identifiant d'authentification. Il contient uniquement un UUID non prédictible `qrCodeId`.
   - Le scan utilise une transaction atomique Firestore pour éviter toute double réclamation du repas (`qrUsed == false`).

---

## 4. Intégration du Microservice de Prédiction IA

L'activité `AdminPredictionActivity` effectue une requête HTTP asynchrone sécurisée vers le point de terminaison `POST /predict` du service FastAPI. Les résultats reçus sont à la fois affichés à l'écran et historisés dans la collection Firestore `predictions`.
