# Modèle d'Intelligence Artificielle & Prédiction de Demande — UniMeal

Ce document présente les détails méthodologiques, théoriques et expérimentaux du système de prédiction de la demande en repas pour le **Restaurant Universitaire de Nabeul, Tunisie**.

---

## 1. Contexte & Problématique Métier

Les restaurants universitaires tunisiens font face à deux défis majeurs quotidiens :
1. **Le gaspillage alimentaire** : cuisiner en excès lorsque l'affluence chute (vendredi après-midi, veilles de vacances, météo pluvieuse).
2. **La pénurie de repas** : sous-estimer la demande les jours de grande affluence (mercredi, plats populaires comme le Couscous ou la Makrouna), entraînant des étudiants non servis.

Le restaurant opère exclusivement sur deux créneaux :
- **Déjeuner** : 11h30 – 14h00 (capacité max : 800 couverts)
- **Dîner** : 18h30 – 20h30 (capacité max : 400 couverts)
*(Aucun service de petit-déjeuner n'est assuré).*

---

## 2. Jeu de Données Synthétique & Spécificités Tunisiennes

Le dataset `unimeal_meal_demand.csv` (~19 500 lignes, 2014-2026) intègre :
- **Les jours fériés nationaux tunisiens** (Fête de l'Indépendance, Journée des Martyrs, Fête de la République, etc.).
- **Les fêtes religieuses mobiles** (Aïd al-Fitr, Aïd al-Adha, Mouled).
- **Le calendrier universitaire tunisien** (vacances d'hiver, printemps et sessions d'examens).
- **Les plats typiques tunisiens** et leur popularité relative auprès des étudiants de Nabeul :
  - *Couscous au poisson frais de Nabeul* (score : 1.22 — spécialité côtière du Cap Bon).
  - *Couscous à l'agneau et légumes* (score : 1.20).
  - *Makrouna fell piquante au poulet* (score : 1.18).
  - *Ojja merguez artisanale aux œufs* (score : 1.15).
  - *Riz Djerbien à la vapeur* (score : 1.08).
  - *Mosli d'agneau au four* (score : 1.12).
  - *Kafteji tunisien aux œufs et foie* (score : 1.14).
  - *Loubia tunisienne au bœuf* (score : 0.97).
  - *Market Jelbana aux petits pois* (score : 0.95).

---

## 3. Algorithme d'Apprentissage : RandomForestRegressor

### Justification du Choix
L'algorithme **RandomForestRegressor** (forêt d'arbres décisionnels aléatoires) a été retenu pour les raisons suivantes :
- **Robustesse aux relations non linéaires** : l'effet combiné du jour de la semaine, de la fête religieuse et du type de plat est hautement non linéaire.
- **Faible propension au surapprentissage** grâce au bagging (bootstrap aggregating) et au sous-échantillonnage aléatoire des caractéristiques (`max_features="sqrt"`).
- **Interprétabilité native** via les scores d'importance des variables (Gini importance / Mean Decrease Impurity).

### Hyperparamètres Clés
- `n_estimators` = 200 arbres.
- `max_depth` = 15.
- `min_samples_split` = 5.
- `min_samples_leaf` = 2.
- `random_state` = 42 (reproductibilité absolue).

---

## 4. Stratégie de Validation Temporelle

Le dataset temporel a été découpé strictement de manière chronologique :
- **Train (70%)** : 13 652 observations (du 2014-09-01 au 2023-02-20).
- **Validation (15%)** : 2 926 observations (du 2023-02-20 au 2025-01-06).
- **Test (15%)** : 2 926 observations (du 2025-01-06 au 2026-11-10).

Aucun mélange aléatoire (*shuffling*) n'a été appliqué afin de reproduire exactement les conditions réelles où le modèle prédit l'avenir sans connaître les données futures.

---

## 5. Résultats Expérimentaux & Métriques

Sur l'ensemble de test (données les plus récentes, jamais vues lors de l'entraînement) :

| Métrique | Valeur Obtenue | Interprétation |
|----------|----------------|----------------|
| **MAE** (Mean Absolute Error) | **3.17 repas** | En moyenne, la prédiction ne s'écarte que de 3 repas par rapport à la réalité. |
| **RMSE** (Root Mean Squared Error) | **4.72 repas** | Faible pénalisation des erreurs extrêmes. |
| **R²** (Coefficient de Détermination) | **0.9963** | 99.63% de la variance de la fréquentation est expliquée par les caractéristiques du modèle. |

---

## 6. Importance des Variables Prédictives

Le classement des 5 variables les plus influentes :
1. `total_reservations` (30.8%) : les pré-réservations faites sur l'application mobile représentent le signal précurseur le plus fort.
2. `meal_capacity` (17.2%) : plafond physique du service (déjeuner 800 vs dîner 400).
3. `average_attendance_last_30_days` (14.5%) : tendance générale du mois.
4. `average_attendance_last_7_days` (14.3%) : inertie à court terme.
5. `previous_week_same_day_attendance` (8.0%) : saisonnalité hebdomadaire.

---

## 7. Architecture de Déploiement

Le modèle est sérialisé au format joblib (`models/rf_model.joblib`) et exposé via un serveur asynchrone **FastAPI** (`main.py`).

L'application Android native (`AdminPredictionActivity.java`) interroge le point d'accès `POST /predict`, reçoit la recommandation opérationnelle en temps réel (ex. *"Forte demande prévue — Préparez la capacité maximale"* ou *"Faible demande — Réduisez la production pour limiter le gaspillage"*), et l'enregistre automatiquement dans Cloud Firestore.
