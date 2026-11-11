"""
UniMeal — Générateur de Jeu de Données Synthétique de Demande en Repas
Restaurant Universitaire de Nabeul, Tunisie

Ce script génère un jeu de données réaliste (~19 000 à 20 000 enregistrements)
avec des plats authentiques tunisiens servis au Restaurant Universitaire de Nabeul
et ses annexes de distribution (Pôle Central, Annexe ISET Nabeul, Annexe FS Nabeul).

DISCLAIMER: Ce dataset est entièrement synthétique et a été généré programmatiquement.
Il est conçu pour l'entraînement et l'évaluation du modèle d'apprentissage machine UniMeal.

Usage:
    python generate_dataset.py

Sortie:
    dataset/unimeal_meal_demand.csv (~19 400 enregistrements)
"""

import pandas as pd
import numpy as np
from datetime import date, timedelta
import os

# ─────────────────────────────────────────────────────────────────────────────
# Configuration
# ─────────────────────────────────────────────────────────────────────────────
RANDOM_SEED = 42
START_DATE = date(2014, 9, 1)
END_DATE = date(2026, 11, 10)
LUNCH_CAPACITY = 800
DINNER_CAPACITY = 400

# Jours fériés officiels tunisiens (mois, jour)
TUNISIAN_HOLIDAYS = {
    (1, 1):   "Nouvel An",
    (3, 20):  "Fête de l'Indépendance",
    (4, 9):   "Journée des Martyrs",
    (5, 1):   "Fête du Travail",
    (7, 25):  "Fête de la République",
    (8, 13):  "Fête de la Femme",
    (10, 15): "Fête de l'Évacuation",
}

def is_tunisian_holiday(d: date) -> bool:
    if (d.month, d.day) in TUNISIAN_HOLIDAYS:
        return True
    if (d.month == 5 and d.day in [1, 2, 3]) or (d.month == 7 and d.day in [8, 9, 10]):
        return True
    if d.month == 9 and d.day in [15, 16, 27]:
        return True
    return False


def is_university_vacation(d: date) -> bool:
    if d.month in [7, 8]:
        return True
    if (d.month == 12 and d.day >= 22) or (d.month == 1 and d.day <= 3):
        return True
    if d.month == 3 and 15 <= d.day <= 24:
        return True
    return False


def is_university_holiday(d: date) -> bool:
    return is_tunisian_holiday(d) or is_university_vacation(d)


# ─────────────────────────────────────────────────────────────────────────────
# Plats Typiques Tunisiens (Menu Universitaire de Nabeul)
# ─────────────────────────────────────────────────────────────────────────────

LUNCH_DISHES = [
    # (Plat Principal, Entrée, Accompagnement, Dessert, Popularity Score, Is Special)
    ("Couscous au poisson frais de Nabeul", "Salade Méchouia & Thon", "Piments doux grillés", "Oranges douces de Nabeul", 1.22, 1),
    ("Couscous à l'agneau et légumes du Cap Bon", "Salade Tunisienne", "Sauce couscous parfumée", "Dattes Deglet Nour", 1.20, 1),
    ("Makrouna fell piquante au poulet fermier", "Brik à l'œuf et thon de Mahdia", "Pain tabouna artisanal", "Makroudh de Kairouan", 1.18, 1),
    ("Riz Djerbien à la vapeur aux légumes et foie", "Salade Omek Houria", "Pain de campagne", "Pêches de Mornag", 1.08, 0),
    ("Mosli d'agneau au four aux pommes de terre", "Tajine Tunisien au fromage", "Riz au curcuma", "Crème dessert (Bouza)", 1.12, 0),
    ("Ojja merguez artisanale aux œufs", "Chorba Frik à l'agneau", "Pain tabouna artisanal", "Oranges de Nabeul", 1.15, 0),
    ("Loubia tunisienne au bœuf fondant", "Salade Blankit", "Riz blanc", "Fruits de saison", 0.97, 0),
    ("Kamounia au bœuf et cumin de Nabeul", "Salade Méchouia", "Pain baguette fraîche", "Dattes Deglet Nour", 1.00, 0),
    ("Market Jelbana aux petits pois et viande", "Salade de carottes au cumin", "Pain tabouna", "Yaourt aromatisé", 0.95, 0),
    ("Cuisse de poulet rôtie aux épices nabeuliennes", "Tajine Tunisien au poulet", "Frites fraîches maison", "Fruit de saison", 1.10, 0),
    ("Daurade grillée au cumin et citron", "Salade Tunisienne au thon", "Pommes de terre vapeur", "Tranches de pastèque", 1.14, 1),
]

DINNER_DISHES = [
    ("Ojja merguez artisanale aux œufs", "Salade Tunisienne", "Pain tabouna", "Yaourt nature", 1.16, 0),
    ("Kafteji tunisien complet aux œufs et foie", "Chorba Lsen Asfour", "Pain traditionnel", "Oranges de Nabeul", 1.14, 0),
    ("Tajine Tunisien au poulet et fromage", "Salade Méchouia", "Pommes au four", "Crème vanille", 1.10, 0),
    ("Makrouna sauce tomate aux boulettes de viande", "Salade verte aux olives", "Pain baguette", "Dattes Deglet Nour", 1.15, 0),
    ("Chorba Frik à l'agneau avec Brik au thon", "Salade Omek Houria", "Pain tabouna", "Fruit de saison", 1.18, 1),
    ("Poisson blanc poêlé au carvi et ail", "Salade Blankit", "Riz au safran", "Clémentines de Nabeul", 1.08, 0),
    ("Couscous léger aux légumes de saison", "Salade de betteraves", "Pain de campagne", "Dattes fraîches", 1.05, 0),
    ("Ragoût de lentilles à la tunisienne", "Salade verte au citron", "Pain baguette", "Pomme fraîche", 0.92, 0),
]


def get_tunisian_dish(dow: int, meal_service: int, is_event: bool, rng):
    if meal_service == 0:  # Déjeuner
        if dow == 4:  # Vendredi -> Couscous traditionnel de Nabeul !
            choices = [LUNCH_DISHES[0], LUNCH_DISHES[1]]
            dish = choices[rng.integers(0, len(choices))]
        elif dow == 2 or is_event:  # Mercredi ou événement
            choices = [LUNCH_DISHES[0], LUNCH_DISHES[1], LUNCH_DISHES[2], LUNCH_DISHES[10]]
            dish = choices[rng.integers(0, len(choices))]
        elif dow == 1 or dow == 3:  # Mardi ou Jeudi
            choices = [LUNCH_DISHES[3], LUNCH_DISHES[4], LUNCH_DISHES[9], LUNCH_DISHES[2]]
            dish = choices[rng.integers(0, len(choices))]
        else:  # Lundi
            choices = [LUNCH_DISHES[5], LUNCH_DISHES[6], LUNCH_DISHES[7], LUNCH_DISHES[8]]
            dish = choices[rng.integers(0, len(choices))]
    else:  # Dîner
        dish = DINNER_DISHES[rng.integers(0, len(DINNER_DISHES))]

    return dish


def generate_dataset() -> pd.DataFrame:
    rng = np.random.default_rng(RANDOM_SEED)
    records = []

    # 4 points de distribution du campus universitaire de Nabeul
    distribution_lines = [
        {"id": 1, "name": "Ligne 1 - Plats Traditionnels (Pôle Central)", "cap_factor": 0.35},
        {"id": 2, "name": "Ligne 2 - Pâtes & Spécialités (Pôle Central)", "cap_factor": 0.30},
        {"id": 3, "name": "Comptoir Annexe ISET Nabeul", "cap_factor": 0.20},
        {"id": 4, "name": "Comptoir Annexe Faculté des Sciences Nabeul", "cap_factor": 0.15},
    ]

    current = START_DATE
    daily_history = {}

    while current <= END_DATE:
        if current.weekday() >= 5:
            current += timedelta(days=1)
            continue

        is_holiday = is_university_holiday(current)
        is_event = (current.month in [10, 11, 2, 4] and current.day in [15, 20])

        if current.month in [7, 8]:
            current += timedelta(days=1)
            continue

        if is_holiday and rng.random() < 0.85:
            current += timedelta(days=1)
            continue

        for meal_service in [0, 1]:  # 0=déjeuner, 1=dîner
            base_capacity = LUNCH_CAPACITY if meal_service == 0 else DINNER_CAPACITY
            dow = current.weekday()

            dish_tuple = get_tunisian_dish(dow, meal_service, is_event, rng)
            main_course, starter, side_dish, dessert, dish_popularity, is_special_dish = dish_tuple

            base_rates = {
                0: 0.78,  # Lundi
                1: 0.82,  # Mardi
                2: 0.85,  # Mercredi (jour couscous / pâtes)
                3: 0.80,  # Jeudi
                4: 0.68,  # Vendredi (Couscous traditionnel)
            }
            base_rate = base_rates[dow] * dish_popularity

            if meal_service == 1:
                base_rate *= 0.55

            if is_holiday:
                base_rate *= 0.25

            if is_event:
                base_rate *= rng.uniform(1.15, 1.25)

            month = current.month
            if month in [10, 11, 12, 2, 3, 4]:
                base_rate *= rng.uniform(1.02, 1.07)
            elif month in [5, 6]:
                base_rate *= rng.uniform(0.85, 0.95)

            base_rate = min(base_rate, 0.98)

            date_str = current.isoformat()
            prev_day = (current - timedelta(days=1)).isoformat()
            prev_week = (current - timedelta(days=7)).isoformat()

            for line in distribution_lines:
                line_capacity = int(base_capacity * line["cap_factor"])
                actual_meals = int(line_capacity * base_rate * rng.uniform(0.93, 1.07))
                actual_meals = max(0, min(actual_meals, line_capacity))

                res_rate = rng.uniform(1.08, 1.20)
                total_reservations = int(actual_meals * res_rate)
                total_reservations = min(total_reservations, line_capacity)

                service_key = f"{meal_service}_{line['id']}"

                prev_day_att = 0
                prev_week_att = 0
                if prev_day in daily_history:
                    prev_day_att = daily_history[prev_day].get(service_key, 0)
                if prev_week in daily_history:
                    prev_week_att = daily_history[prev_week].get(service_key, 0)

                avg_7d_vals = []
                avg_30d_vals = []
                for offset in range(1, 31):
                    lookup = (current - timedelta(days=offset)).isoformat()
                    if lookup in daily_history:
                        val = daily_history[lookup].get(service_key, 0)
                        if offset <= 7:
                            avg_7d_vals.append(val)
                        avg_30d_vals.append(val)

                avg_7d = int(np.mean(avg_7d_vals)) if avg_7d_vals else int(actual_meals)
                avg_30d = int(np.mean(avg_30d_vals)) if avg_30d_vals else int(actual_meals)

                menu_category = 1 if (is_special_dish or is_event or dow == 4) else 0

                records.append({
                    "date": date_str,
                    "day_of_week": dow,
                    "month": month,
                    "is_weekend": 0,
                    "is_university_holiday": int(is_holiday),
                    "is_special_event": int(is_event),
                    "meal_service": meal_service,
                    "menu_category": menu_category,
                    "dish_name": main_course,
                    "starter": starter,
                    "side_dish": side_dish,
                    "dessert": dessert,
                    "dish_popularity_score": round(dish_popularity, 2),
                    "distribution_line": line["name"],
                    "total_reservations": total_reservations,
                    "previous_day_attendance": prev_day_att,
                    "previous_week_same_day_attendance": prev_week_att,
                    "average_attendance_last_7_days": avg_7d,
                    "average_attendance_last_30_days": avg_30d,
                    "meal_capacity": line_capacity,
                    "actual_meals_collected": actual_meals,
                })

                if date_str not in daily_history:
                    daily_history[date_str] = {}
                daily_history[date_str][service_key] = actual_meals

        current += timedelta(days=1)

    df = pd.DataFrame(records)
    print(f"Jeu de données généré : {len(df)} lignes")
    print(f"Période temporelle : {df['date'].min()} → {df['date'].max()}")
    print("\nRépartition des plats tunisiens phares :")
    print(df["dish_name"].value_counts())
    return df


if __name__ == "__main__":
    os.makedirs(os.path.dirname(os.path.abspath(__file__)), exist_ok=True)
    output_path = os.path.join(os.path.dirname(os.path.abspath(__file__)), "unimeal_meal_demand.csv")

    df = generate_dataset()
    df.to_csv(output_path, index=False, encoding="utf-8")
    print(f"\n✅ Dataset généré avec succès ({len(df)} lignes) : {output_path}")
