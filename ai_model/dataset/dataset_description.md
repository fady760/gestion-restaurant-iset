# Description Détaillée du Jeu de Données — UniMeal

## 1. Objectif du Jeu de Données
Le jeu de données `unimeal_meal_demand.csv` a été spécialement élaboré pour l'entraînement et l'évaluation d'algorithmes d'apprentissage automatique supervisé (notamment `RandomForestRegressor`). Son but est de prédire avec précision le nombre de repas consommés quotidiennement au Restaurant Universitaire de Nabeul, afin de guider les équipes de gestion dans l'approvisionnement et la préparation des repas et ainsi réduire le gaspillage alimentaire.

---

## 2. Ingénierie des Caractéristiques (Feature Engineering)

### Caractéristiques Temporelles
- `day_of_week` : Indice du jour de la semaine (0 pour Lundi à 4 pour Vendredi). Le vendredi enregistre une baisse structurelle significative due au retour d'un grand nombre d'étudiants dans leurs villes d'origine.
- `month` : Mois de l'année (1 à 12). Reflète les cycles académiques annuels (périodes d'examens intenses en janvier/mai, rentrée en septembre/octobre, été creux).

### Indicateurs Binaires de Calendrier
- `is_university_holiday` : Variable binaire marquant les jours fériés tunisiens (Nouvel An, Fête de l'Indépendance, Fête du Travail, Aïd, etc.) ainsi que les vacances universitaires officielles d'hiver et de printemps.
- `is_special_event` : Événements associatifs, journées d'intégration ou conférences sur le campus qui augmentent temporairement l'affluence.

### Caractéristiques Décalées (Lagged / Autoregressive Features)
- `previous_day_attendance` : Fréquentation enregistrée le jour ouvré précédent. Elle capture la persistance à court terme.
- `previous_week_same_day_attendance` : Fréquentation du même jour de la semaine précédente, essentielle pour capturer la saisonnalité hebdomadaire.
- `average_attendance_last_7_days` : Moyenne mobile lissée sur les 7 derniers jours ouvrés.
- `average_attendance_last_30_days` : Tendance de moyen terme (sur 30 jours ouvrés).

### Données d'Engagement et Capacité
- `total_reservations` : Nombre de pré-réservations effectuées par les étudiants via l'application UniMeal. Facteur prédictif déterminant.
- `meal_service` : 0 pour Déjeuner (11h30 - 14h00), 1 pour Dîner (18h30 - 20h30).
- `menu_category` : 0 pour un menu standard, 1 pour un menu à thème / spécial.
- `meal_capacity` : Capacité physique maximale fixée pour le service (800 couverts pour le déjeuner, 400 pour le dîner).

---

## 3. Variable Cible (Target)
- `actual_meals_collected` : Nombre réel de plateaux repas retirés et scannés lors du service. Il s'agit de la vérité terrain (ground truth).

---

## 4. Stratégie de Découpage (Split Temporel)
Comme il s'agit d'une série temporelle avec caractéristiques autorégressives :
- **Entraînement (Train)** : 70% chronologique initial.
- **Validation (Validation)** : 15% chronologique intermédiaire.
- **Test (Test)** : 15% chronologique final (les données les plus récentes).

L'utilisation d'un split aléatoire standard (`train_test_split` avec `shuffle=True`) est strictement proscrite car elle introduirait une fuite d'information temporelle (*data leakage*).
