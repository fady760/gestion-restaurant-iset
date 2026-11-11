"""
UniMeal — Script d'Initialisation des Menus Tunisiens (Restaurant Universitaire de Nabeul)

Ce script peuple la collection Firestore 'menus' avec des menus tunisiens authentiques
(Couscous au poisson de Nabeul, Makrouna fell, Ojja merguez, etc.) pour la semaine en cours.
Services strictement restreints au DÉJEUNER et au DÎNER (aucun petit-déjeuner).

Prérequis:
    pip install firebase-admin

Usage:
    python seed_tunisian_menus.py --service-account /chemin/vers/serviceAccountKey.json
"""

import sys
import argparse
from datetime import date, timedelta

try:
    import firebase_admin
    from firebase_admin import credentials, firestore
except ImportError:
    print("❌ Installez firebase-admin d'abord: pip install firebase-admin")
    sys.exit(1)


# Menus types tunisiens pour Restaurant Universitaire de Nabeul
TUNISIAN_WEEKLY_MENUS = [
    {
        "day_offset": 0,
        "name": "Lundi — Loubia Tunisienne au Bœuf Fondant",
        "mealService": "lunch",
        "starter": "Chorba Frik à l'agneau",
        "mainCourse": "Loubia au bœuf mijoté et sauce tomate épicée",
        "sideDish": "Riz blanc au curcuma",
        "dessert": "Oranges douces de Nabeul",
        "beverage": "Eau minérale Safia",
        "capacity": 800,
        "status": "published",
        "description": "Ragoût traditionnel de haricots blancs au bœuf fondant, plat chaud d'hiver."
    },
    {
        "day_offset": 0,
        "name": "Lundi Soir — Ojja Merguez Artisanale aux Œufs",
        "mealService": "dinner",
        "starter": "Salade Tunisienne au concombre et menthe",
        "mainCourse": "Ojja aux merguez traditionnelles et œufs pochés",
        "sideDish": "Pain tabouna artisanal",
        "dessert": "Yaourt nature",
        "beverage": "Eau minérale",
        "capacity": 400,
        "status": "published",
        "description": "Dîner rapide et savoureux typiquement tunisien."
    },
    {
        "day_offset": 1,
        "name": "Mardi — Riz Djerbien à la Vapeur",
        "mealService": "lunch",
        "starter": "Salade Omek Houria aux œufs et olives",
        "mainCourse": "Riz Djerbien à la vapeur aux légumes frais, persil et foie",
        "sideDish": "Pain de campagne",
        "dessert": "Pêches de Mornag / Fruits de saison",
        "beverage": "Jus de citronnade fraîche",
        "capacity": 800,
        "status": "published",
        "description": "Plat traditionnel cuit à la vapeur avec herbes aromatiques et épices tunisiennes."
    },
    {
        "day_offset": 1,
        "name": "Mardi Soir — Kafteji Tunisien & Foie Grillé",
        "mealService": "dinner",
        "starter": "Chorba Lsen Asfour (langue d'oiseau)",
        "mainCourse": "Kafteji nabeulien concassé aux œufs et foie",
        "sideDish": "Frites fraîches maison",
        "dessert": "Clémentines de Nabeul",
        "beverage": "Eau minérale",
        "capacity": 400,
        "status": "published",
        "description": "Légumes d'été frits et concassés avec piments doux et courge."
    },
    {
        "day_offset": 2,
        "name": "Mercredi — Makrouna Fell Piquante au Poulet Fermier",
        "mealService": "lunch",
        "starter": "Brik à l'œuf et thon de Mahdia",
        "mainCourse": "Makrouna fell à la sauce piquante et poulet fermier",
        "sideDish": "Pain tabouna artisanal",
        "dessert": "Makroudh de Kairouan au miel",
        "beverage": "Eau minérale Safia",
        "capacity": 800,
        "status": "published",
        "description": "Les fameuses pâtes tunisiennes bien relevées à la harissa de Nabeul."
    },
    {
        "day_offset": 2,
        "name": "Mercredi Soir — Poisson Blanc Poêlé au Carvi",
        "mealService": "dinner",
        "starter": "Salade Blankit",
        "mainCourse": "Filet de poisson blanc poêlé au carvi et ail",
        "sideDish": "Riz au safran",
        "dessert": "Pommes fraîches",
        "beverage": "Eau minérale",
        "capacity": 400,
        "status": "published",
        "description": "Dîner léger à base de poisson frais de la côte de Nabeul."
    },
    {
        "day_offset": 3,
        "name": "Jeudi — Mosli d'Agneau au Four",
        "mealService": "lunch",
        "starter": "Tajine Tunisien au poulet et fromage",
        "mainCourse": "Mosli d'agneau au four aux pommes de terre et tomates",
        "sideDish": "Sauce dorée au curcuma & piments",
        "dessert": "Crème dessert traditionnelle (Bouza)",
        "beverage": "Eau minérale Marwa",
        "capacity": 800,
        "status": "published",
        "description": "Plat mijoté au four doré avec ail, carvi et coriandre."
    },
    {
        "day_offset": 3,
        "name": "Jeudi Soir — Makrouna Sauce Tomate aux Boulettes",
        "mealService": "dinner",
        "starter": "Salade verte aux olives",
        "mainCourse": "Pâtes sauce tomate aux boulettes de viande hachée",
        "sideDish": "Pain baguette",
        "dessert": "Dattes Deglet Nour",
        "beverage": "Eau minérale",
        "capacity": 400,
        "status": "published",
        "description": "Pâtes du soir avec boulettes savoureuses."
    },
    {
        "day_offset": 4,
        "name": "Vendredi — Grand Couscous au Poisson Frais de Nabeul",
        "mealService": "lunch",
        "starter": "Salade Méchouia aux olives & thon",
        "mainCourse": "Couscous au mérou frais et légumes du Cap Bon",
        "sideDish": "Piments doux grillés & sauce couscous parfumée",
        "dessert": "Oranges douces de Nabeul",
        "beverage": "Eau minérale Safia",
        "capacity": 800,
        "status": "published",
        "description": "Le plat emblématique du vendredi au restaurant universitaire de Nabeul."
    },
    {
        "day_offset": 4,
        "name": "Vendredi Soir — Tajine Maadnous & Salade Méchouia",
        "mealService": "dinner",
        "starter": "Salade Méchouia à l'huile d'olive",
        "mainCourse": "Grand Tajine Tunisien au persil, poulet et fromage",
        "sideDish": "Pain baguette fraîche",
        "dessert": "Dattes Deglet Nour",
        "beverage": "Eau minérale Safia",
        "capacity": 400,
        "status": "published",
        "description": "Repas convivial du vendredi soir."
    }
]


def seed(cred_path: str):
    cred = credentials.Certificate(cred_path)
    firebase_admin.initialize_app(cred)
    db = firestore.client()

    today = date.today()
    print(f"Initialisation des menus tunisiens pour la semaine du {today}...")

    menus_ref = db.collection("menus")

    for item in TUNISIAN_WEEKLY_MENUS:
        menu_date = today + timedelta(days=item["day_offset"])
        doc_data = {
            "name": item["name"],
            "date": menu_date.strftime("%Y-%m-%d"),
            "mealService": item["mealService"],
            "starter": item["starter"],
            "mainCourse": item["mainCourse"],
            "sideDish": item["sideDish"],
            "dessert": item["dessert"],
            "beverage": item["beverage"],
            "description": item["description"],
            "capacity": item["capacity"],
            "reservedCount": 0,
            "status": item["status"],
            "imageUrl": "",
            "createdAt": firestore.SERVER_TIMESTAMP
        }

        doc_ref = menus_ref.document()
        doc_data["id"] = doc_ref.id
        doc_ref.set(doc_data)
        print(f"  [OK] {item['name']} ({doc_data['date']}) — {item['mealService']}")

    print(f"\n✅ {len(TUNISIAN_WEEKLY_MENUS)} menus tunisiens créés avec succès dans Firestore !")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Peupler Firestore avec des menus tunisiens pour RU Nabeul")
    parser.add_argument("--service-account", required=True, help="Chemin vers la clé de compte de service JSON Firebase")
    args = parser.parse_args()

    seed(args.service_account)
