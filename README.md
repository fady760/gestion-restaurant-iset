# UniMeal 🍽️

**Plateforme de Gestion du Restaurant Universitaire de Nabeul**

Application Android native pour la gestion numérique du restaurant universitaire, avec prédiction intelligente de la demande en repas.

---

## 📋 Table des matières

1. [Vue d'ensemble](#vue-densemble)
2. [Technologies utilisées](#technologies-utilisées)
3. [Prérequis](#prérequis)
4. [Configuration Firebase](#configuration-firebase)
5. [Lancement de l'API IA](#lancement-de-lapi-ia)
6. [Configuration de l'application Android](#configuration-de-lapplication-android)
7. [Construction et exécution](#construction-et-exécution)
8. [Création du compte administrateur](#création-du-compte-administrateur)
9. [Structure du projet](#structure-du-projet)
10. [Architecture](#architecture)

---

## Vue d'ensemble

UniMeal est une application Android native développée pour le **Restaurant Universitaire de Nabeul, Tunisie**.

### Fonctionnalités principales

**Espace Étudiant:**
- Consultation des menus du jour et de la semaine
- Réservation de repas avec QR code
- Historique des réservations
- Soumission de retours d'expérience

**Espace Administrateur:**
- Tableau de bord avec statistiques en temps réel
- Gestion des menus (création, publication, modification)
- Validation des QR codes pour la distribution des repas
- Gestion des étudiants
- **Prédiction de la demande par intelligence artificielle** (RandomForestRegressor)
- Paramètres du restaurant

---

## Technologies utilisées

| Composant | Technologie |
|-----------|-------------|
| Android | Java + XML layouts |
| Backend | Firebase (Auth, Firestore, Storage) |
| QR Code | ZXing (journeyapps) |
| IA / ML | Python + Scikit-learn + FastAPI |
| Images | Glide |
| Charts | MPAndroidChart |

---

## Prérequis

### Pour l'application Android
- Android Studio Hedgehog (2023.1.1) ou plus récent
- JDK 17 ou plus récent
- Android SDK (API 24 minimum, cible API 34)
- Un projet Firebase (voir section suivante)

### Pour l'API IA (prédiction)
- Python 3.10 ou plus récent
- pip

---

## Configuration Firebase

> ⚠️ **IMPORTANT**: L'application ne fonctionnera pas sans `google-services.json`.

### Étape 1 — Créer un projet Firebase

1. Allez sur [https://console.firebase.google.com](https://console.firebase.google.com)
2. Cliquez **Ajouter un projet** → Nom: `UniMeal-Nabeul`
3. Cliquez **Créer le projet**

### Étape 2 — Ajouter l'application Android

1. Dans la console Firebase, cliquez l'icône **Android**
2. Package: `com.unimeal.nabeul` *(exactement ce nom)*
3. Cliquez **Enregistrer l'application**
4. Téléchargez `google-services.json`
5. **Placez le fichier ici:**
   ```
   android-app/app/google-services.json
   ```

### Étape 3 — Activer les services Firebase

1. **Authentication** → Méthodes de connexion → **E-mail/Mot de passe** → Activer
2. **Firestore Database** → Créer la base de données → Mode production → Région `europe-west3`
3. **Storage** → Commencer → Mode production

### Étape 4 — Déployer les règles de sécurité

Copiez le contenu de `firebase/firestore.rules` dans:
**Console Firebase → Firestore → Règles → Modifier → Publier**

Consultez [`firebase/README.md`](firebase/README.md) pour les instructions détaillées.

---

## Lancement de l'API IA

```bash
# 1. Aller dans le dossier AI
cd UniMeal/ai_model

# 2. Créer un environnement virtuel
python -m venv venv
venv\Scripts\activate      # Windows
# source venv/bin/activate # macOS/Linux

# 3. Installer les dépendances
pip install -r requirements.txt

# 4. Générer le dataset synthétique
python dataset/generate_dataset.py

# 5. Entraîner le modèle
python train_model.py

# 6. Lancer le serveur API
uvicorn main:app --host 0.0.0.0 --port 8000 --reload
```

L'API sera disponible sur `http://localhost:8000`
Documentation Swagger: `http://localhost:8000/docs`

> **Pour l'émulateur Android**: L'URL par défaut est `http://10.0.2.2:8000/` (configurée dans `app/build.gradle`).

---

## Configuration de l'application Android

### URL de l'API IA

Dans [`android-app/app/build.gradle`](android-app/app/build.gradle), modifiez si nécessaire:

```groovy
buildConfigField "String", "AI_API_BASE_URL", '"http://10.0.2.2:8000/"'
```

- **Émulateur**: `http://10.0.2.2:8000/` (défaut — ne pas changer)
- **Appareil physique**: remplacez par l'IP de votre ordinateur, ex. `http://192.168.1.100:8000/`

---

## Construction et exécution

1. Ouvrez Android Studio
2. **File → Open** → Sélectionnez `android-app/`
3. Attendez que Gradle synchronise
4. Placez `google-services.json` dans `app/` si ce n'est pas déjà fait
5. **Run → Run 'app'** (Shift+F10)

> L'application requiert Android 7.0 (API 24) minimum.

---

## Création du compte administrateur

Le rôle administrateur **ne peut pas** être choisi lors de l'inscription — il doit être configuré manuellement.

**Étape 1** — Créer l'utilisateur dans Firebase Auth:
- Console Firebase → Authentication → Utilisateurs → **Ajouter un utilisateur**
- Email: `admin@ru-nabeul.tn`
- Mot de passe: (votre choix)
- Copiez l'**UID** généré

**Étape 2** — Créer le document Firestore:
- Console Firebase → Firestore → Collection `users` → **Ajouter un document**
- ID du document: (l'UID copié)
- Champs:

| Champ | Type | Valeur |
|-------|------|--------|
| `uid` | string | (l'UID) |
| `fullName` | string | `Administrateur RU Nabeul` |
| `email` | string | `admin@ru-nabeul.tn` |
| `studentId` | string | `ADMIN-001` |
| `role` | string | `admin` |
| `isActive` | boolean | `true` |
| `createdAt` | timestamp | (maintenant) |
| `profileImageUrl` | string | *(vide)* |

**Étape 3** — Connectez-vous dans l'application avec cet email et mot de passe.

---

## Structure du projet

```
UniMeal/
├── android-app/                    ← Projet Android Studio
│   ├── app/
│   │   ├── build.gradle
│   │   ├── google-services.json    ← À placer ici !
│   │   ├── proguard-rules.pro
│   │   └── src/main/
│   │       ├── AndroidManifest.xml
│   │       ├── java/com/unimeal/nabeul/
│   │       │   ├── activities/     ← 19 activités
│   │       │   ├── adapters/       ← RecyclerView adapters
│   │       │   ├── firebase/       ← FirebaseManager, FCM
│   │       │   ├── models/         ← User, Menu, Reservation...
│   │       │   ├── repositories/   ← Couche données Firestore
│   │       │   └── utils/          ← Constants, DateUtils...
│   │       └── res/
│   │           ├── layout/         ← Tous les layouts XML
│   │           ├── values/         ← Couleurs, strings, thèmes
│   │           └── drawable/       ← Icônes, backgrounds
│   ├── build.gradle
│   └── settings.gradle
│
├── ai_model/                       ← Service IA Python
│   ├── dataset/
│   │   ├── generate_dataset.py     ← Générateur de données
│   │   └── unimeal_meal_demand.csv ← Dataset (généré)
│   ├── models/
│   │   ├── rf_model.joblib         ← Modèle entraîné
│   │   └── feature_names.json      ← Métadonnées
│   ├── results/                    ← Graphiques d'évaluation
│   ├── main.py                     ← API FastAPI
│   ├── train_model.py              ← Entraînement
│   ├── evaluate_model.py           ← Évaluation + graphiques
│   ├── predict.py                  ← CLI de prédiction
│   └── requirements.txt
│
├── firebase/
│   ├── firestore.rules             ← Règles de sécurité
│   ├── firestore.indexes.json      ← Index composites
│   └── README.md                   ← Instructions Firebase
│
├── docs/
│   ├── architecture.md
│   ├── database.md
│   ├── setup.md
│   └── ai_model.md
│
└── README.md                       ← Ce fichier
```

---

## Architecture

L'application suit le pattern **Repository** avec séparation claire des couches:

```
UI (Activities/Adapters)
        ↓
  Repositories (UserRepository, MenuRepository, etc.)
        ↓
  FirebaseManager (singleton Auth + Firestore + Storage)
        ↓
  Firebase Cloud Services
```

Consultez [`docs/architecture.md`](docs/architecture.md) pour les détails complets.

---

## Notes importantes

- Toutes les authentifications sont gérées par **Firebase Authentication** — aucun mot de passe n'est stocké dans Firestore.
- Le QR code encode uniquement un identifiant UUID anonyme — jamais de données personnelles.
- Les transactions Firestore sont utilisées pour les réservations (prévention de surbooking) et la validation QR (prévention de double scan).
- Le modèle ML est entraîné sur des données **synthétiques** — les prédictions seraient plus précises avec de vraies données d'historique.

---

*Projet universitaire — Développé pour Restaurant Universitaire de Nabeul, Tunisie*
