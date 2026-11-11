# UniMeal — Synthetic Meal Demand Dataset

## ⚠️ DISCLAIMER — DONNÉES SYNTHÉTIQUES

> **Ce dataset est entièrement synthétique.**
> Il a été généré programmatiquement à des fins académiques uniquement.
> Il ne représente PAS des données réelles du Restaurant Universitaire de Nabeul.
> Les valeurs, statistiques et tendances sont simulées pour démontrer les capacités du modèle ML.

---

## Overview

| Propriété | Valeur |
|-----------|--------|
| Nom du fichier | `unimeal_meal_demand.csv` |
| Nombre de lignes | ~20 000 |
| Période temporelle | 2022-09-01 → 2026-11-10 |
| Services couverts | Déjeuner (lunch) + Dîner (dinner) |
| Random Seed | 42 (reproductible) |
| Script générateur | `generate_dataset.py` |

---

## Colonnes

| Colonne | Type | Description |
|---------|------|-------------|
| `date` | string (YYYY-MM-DD) | Date du service |
| `day_of_week` | int (0–4) | Jour: 0=Lundi, 4=Vendredi |
| `month` | int (1–12) | Mois de l'année |
| `is_weekend` | int (0/1) | Toujours 0 (weekends exclus) |
| `is_university_holiday` | int (0/1) | 1 si vacances universitaires ou fête nationale |
| `is_special_event` | int (0/1) | 1 si événement spécial |
| `meal_service` | int (0/1) | 0=Déjeuner, 1=Dîner |
| `menu_category` | int (0/1) | 0=Menu ordinaire, 1=Menu spécial |
| `total_reservations` | int | Nombre de réservations enregistrées |
| `previous_day_attendance` | int | Repas distribués le jour précédent |
| `previous_week_same_day_attendance` | int | Repas du même jour la semaine précédente |
| `average_attendance_last_7_days` | int | Moyenne mobile sur 7 jours |
| `average_attendance_last_30_days` | int | Moyenne mobile sur 30 jours |
| `meal_capacity` | int | Capacité maximale du service |
| `actual_meals_collected` | int | **Variable cible** — Repas effectivement récupérés |

---

## Modèles et tendances simulés

- **Jours ouvrables**: Lundi à Vendredi uniquement (restaurant fermé les weekends).
- **Taux de fréquentation de base**:
  - Lundi : ~78%
  - Mardi : ~82%
  - Mercredi : ~85%
  - Jeudi : ~80%
  - Vendredi : ~65% (départs en weekend vers d'autres gouvernorats)
- **Service Dîner**: Fréquentation moyenne d'environ 55% de celle du déjeuner.
- **Vacances et jours fériés**: Baisse drastique de ~75% de la fréquentation habituelle.
- **Événements spéciaux**: Augmentation de 15% à 25% de la fréquentation.
- **Réservations préalables**: Représentent un indicateur prédictif majeur (~80–90% de taux de présence effectif).

---

## Régénération du jeu de données

```bash
cd ai_model
python dataset/generate_dataset.py
```
