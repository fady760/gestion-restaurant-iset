# Modèle de Données & Schéma Firestore — UniMeal

Ce document décrit en détail les collections, documents, champs et index utilisés dans Cloud Firestore pour UniMeal.

---

## 1. Schéma des Collections

### Collection `users`
Stocke les profils des utilisateurs (étudiants et administrateurs).
- **ID du document** : UID Firebase Authentication de l'utilisateur.
- **Champs** :
  - `uid` *(string)* : Identifiant unique Firebase Auth.
  - `fullName` *(string)* : Nom et prénom complets.
  - `email` *(string)* : Adresse email institutionnelle / personnelle.
  - `studentId` *(string)* : Numéro de carte d'étudiant ou matricule.
  - `role` *(string)* : `"student"` ou `"admin"`.
  - `isActive` *(boolean)* : Statut du compte (activé/désactivé).
  - `createdAt` *(timestamp)* : Date de création du compte.
  - `profileImageUrl` *(string)* : URL de la photo de profil (facultatif).

---

### Collection `menus`
Gère les menus journaliers du restaurant.
- **ID du document** : UUID généré ou auto-ID Firestore.
- **Champs** :
  - `id` *(string)* : Identifiant du menu.
  - `name` *(string)* : Titre du menu (ex. "Menu Spécial Couscous").
  - `date` *(string)* : Date au format `YYYY-MM-DD`.
  - `mealService` *(string)* : `"déjeuner"` ou `"dîner"`.
  - `starter` *(string)* : Entrée (ex. Salade Méchouia).
  - `mainCourse` *(string)* : Plat principal (ex. Couscous au poisson).
  - `sideDish` *(string)* : Accompagnement ou garniture.
  - `dessert` *(string)* : Dessert ou fruit de saison.
  - `description` *(string)* : Description détaillée ou allergènes.
  - `capacity` *(number)* : Nombre maximum de repas pouvant être servis.
  - `reservedCount` *(number)* : Compteur incrémental des réservations confirmées.
  - `status` *(string)* : `"published"` (visible aux étudiants) ou `"draft"`.
  - `imageUrl` *(string)* : URL Firebase Storage de la photo du plat.
  - `createdAt` *(timestamp)* : Date d'ajout.

---

### Collection `reservations`
Gère les réservations de repas effectuées par les étudiants.
- **ID du document** : Auto-ID Firestore.
- **Champs** :
  - `id` *(string)* : Identifiant de réservation.
  - `studentId` *(string)* : UID de l'étudiant.
  - `studentName` *(string)* : Nom de l'étudiant au moment de la réservation.
  - `menuId` *(string)* : Référence au menu concerné.
  - `date` *(string)* : Date du repas (`YYYY-MM-DD`).
  - `mealService` *(string)* : Service (`"déjeuner"` ou `"dîner"`).
  - `status` *(string)* : `"confirmée"`, `"annulée"`, `"récupérée"`, ou `"non présentée"`.
  - `qrCodeId` *(string)* : UUID unique généré pour l'encodage du QR code.
  - `qrUsed` *(boolean)* : Marqueur booléen garantissant qu'un QR code n'est scanné qu'une seule fois.
  - `createdAt` *(timestamp)* : Heure de réservation.

---

### Collection `meal_collections`
Historique d'audit des plateaux effectivement distribués lors du pointage à la cantine.
- **ID du document** : Auto-ID Firestore.
- **Champs** :
  - `reservationId` *(string)* : Référence à la réservation validée.
  - `studentId` *(string)* : UID de l'étudiant.
  - `date` *(string)* : Date du service (`YYYY-MM-DD`).
  - `mealService` *(string)* : Service servi.
  - `collectedAt` *(timestamp)* : Date et heure précises du scan.

---

### Collection `feedback`
Avis et réclamations déposés par les étudiants.
- **ID du document** : Auto-ID Firestore.
- **Champs** :
  - `id` *(string)* : Identifiant du retour.
  - `studentId` *(string)* : UID de l'auteur.
  - `studentName` *(string)* : Nom affiché.
  - `rating` *(number)* : Note entière de 1 à 5 étoiles.
  - `category` *(string)* : Catégorie (`"Qualité"`, `"Quantité"`, `"Hygiène"`, `"Service"`, `"Autre"`).
  - `comment` *(string)* : Commentaire textuel.
  - `createdAt` *(timestamp)* : Date de publication.

---

### Collection `announcements`
Notes d'information diffusées aux usagers du restaurant.
- **ID du document** : Auto-ID Firestore.
- **Champs** :
  - `id` *(string)* : Identifiant de l'annonce.
  - `title` *(string)* : Titre de l'annonce.
  - `body` *(string)* : Contenu du message.
  - `isActive` *(boolean)* : Visibilité de l'annonce.
  - `createdAt` *(timestamp)* : Date d'émission.

---

### Collection `predictions`
Historique des prédictions calculées par le modèle d'IA pour les gestionnaires.
- **ID du document** : Auto-ID Firestore.
- **Champs** :
  - `id` *(string)* : Identifiant du rapport.
  - `predictionDate` *(string)* : Date ciblée (`YYYY-MM-DD`).
  - `mealService` *(string)* : Service (`"Déjeuner"` ou `"Dîner"`).
  - `predictedMeals` *(number)* : Estimation numérique de plateaux à préparer.
  - `totalCapacity` *(number)* : Capacité totale configurée.
  - `modelName` *(string)* : Nom de l'algorithme (`"RandomForestRegressor"`).
  - `dataSource` *(string)* : Origine des données (`"synthetic_demo"`).
  - `createdAt` *(timestamp)* : Date du calcul.

---

### Collection `restaurant_settings`
Paramétrage global de l'établissement.
- **Document unique** : `settings`
- **Champs** :
  - `restaurantName` *(string)* : "Restaurant Universitaire de Nabeul".
  - `lunchService` *(string)* : "11:30 - 14:00".
  - `dinnerService` *(string)* : "18:30 - 20:30".
  - `lunchCapacity` *(number)* : 800.
  - `dinnerCapacity` *(number)* : 400.
  - `cancellationDeadlineHours` *(number)* : 2.
  - `openingHours` *(string)* : "Lundi - Vendredi: 11h30-14h00 / 18h30-20h30".
  - `updatedAt` *(timestamp)* : Dernière mise à jour.
