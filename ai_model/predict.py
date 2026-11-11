"""
UniMeal — Standalone CLI Prediction Script
Restaurant Universitaire de Nabeul

Use this script to make predictions from the command line without starting
the FastAPI server.

Usage:
    python predict.py --date 2026-11-15 --service lunch
    python predict.py --date 2026-11-15 --service dinner --reservations 450
    python predict.py --help
"""

import os
import sys
import json
import argparse
import joblib
import pandas as pd
import numpy as np
from datetime import date, datetime

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
MODEL_PATH = os.path.join(BASE_DIR, "models", "rf_model.joblib")
FEATURE_NAMES_PATH = os.path.join(BASE_DIR, "models", "feature_names.json")


def load_model():
    if not os.path.exists(MODEL_PATH):
        print("❌ Model not found. Run 'python train_model.py' first.")
        sys.exit(1)
    model = joblib.load(MODEL_PATH)
    with open(FEATURE_NAMES_PATH, "r", encoding="utf-8") as f:
        metadata = json.load(f)
    return model, metadata


def parse_date(date_str: str) -> date:
    try:
        return datetime.strptime(date_str, "%Y-%m-%d").date()
    except ValueError:
        print(f"❌ Invalid date format: {date_str}. Use YYYY-MM-DD.")
        sys.exit(1)


def build_feature_vector(prediction_date: date, service: int, metadata: dict,
                         reservations: int = None) -> dict:
    """Build feature vector, using dataset means as fallbacks for lagged features."""
    means = metadata.get("dataset_means", {})

    is_weekend = int(prediction_date.weekday() >= 5)
    capacity = metadata.get("lunch_capacity", 800) if service == 0 else metadata.get("dinner_capacity", 400)

    if reservations is None:
        reservations = int(capacity * 0.75)

    return {
        "day_of_week": prediction_date.weekday(),
        "month": prediction_date.month,
        "is_weekend": is_weekend,
        "is_university_holiday": 0,
        "is_special_event": 0,
        "meal_service": service,
        "menu_category": 1 if prediction_date.weekday() == 2 else 0,
        "total_reservations": reservations,
        "previous_day_attendance": int(means.get("previous_day_attendance", capacity * 0.70)),
        "previous_week_same_day_attendance": int(means.get("previous_week_same_day_attendance", capacity * 0.70)),
        "average_attendance_last_7_days": int(means.get("average_attendance_last_7_days", capacity * 0.70)),
        "average_attendance_last_30_days": int(means.get("average_attendance_last_30_days", capacity * 0.70)),
        "meal_capacity": capacity,
    }


def make_prediction(model, metadata: dict, features: dict) -> dict:
    feature_names = metadata["feature_names"]
    df = pd.DataFrame([features])[feature_names]
    prediction = model.predict(df)[0]
    predicted = max(0, int(round(prediction)))
    capacity = features["meal_capacity"]
    service_name = "Déjeuner" if features["meal_service"] == 0 else "Dîner"

    pct = (predicted / capacity * 100) if capacity > 0 else 0

    if pct >= 85:
        recommendation = "⚠️  Forte demande prévue — Préparez la capacité maximale."
    elif pct >= 60:
        recommendation = "✅ Demande normale — Préparez selon les prévisions."
    else:
        recommendation = "📉 Faible demande prévue — Réduisez la production pour éviter le gaspillage."

    return {
        "predicted_meals": predicted,
        "meal_capacity": capacity,
        "utilization_pct": round(pct, 1),
        "meal_service": service_name,
        "recommendation": recommendation,
    }


def main():
    parser = argparse.ArgumentParser(
        description="UniMeal — Prédiction de la demande en repas",
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""
Exemples:
  python predict.py --date 2026-11-15 --service lunch
  python predict.py --date 2026-11-20 --service dinner --reservations 200
        """,
    )
    parser.add_argument("--date", required=True, help="Date de prédiction (YYYY-MM-DD)")
    parser.add_argument("--service", required=True, choices=["lunch", "dinner"],
                        help="Service: lunch (déjeuner) ou dinner (dîner)")
    parser.add_argument("--reservations", type=int, default=None,
                        help="Nombre de réservations (optionnel)")
    parser.add_argument("--json", action="store_true", help="Sortie au format JSON")

    args = parser.parse_args()

    model, metadata = load_model()

    pred_date = parse_date(args.date)
    service = 0 if args.service == "lunch" else 1

    if pred_date.weekday() >= 5:
        print(f"⚠️  {pred_date} est un weekend — le restaurant est fermé.")
        sys.exit(0)

    features = build_feature_vector(pred_date, service, metadata, args.reservations)
    result = make_prediction(model, metadata, features)

    if args.json:
        print(json.dumps(result, ensure_ascii=False, indent=2))
    else:
        service_lbl = "Déjeuner" if service == 0 else "Dîner"
        print(f"\n{'='*55}")
        print(f"  UniMeal — Prédiction de demande")
        print(f"{'='*55}")
        print(f"  Date    : {pred_date}")
        print(f"  Service : {service_lbl}")
        print(f"  Prédit  : {result['predicted_meals']} repas")
        print(f"  Capacité: {result['meal_capacity']} repas")
        print(f"  Taux    : {result['utilization_pct']}%")
        print(f"\n  {result['recommendation']}")
        print(f"{'='*55}\n")


if __name__ == "__main__":
    main()
