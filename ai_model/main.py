"""
UniMeal — FastAPI Prediction Service
Restaurant Universitaire de Nabeul

Expose le modèle RandomForestRegressor pour prédire la demande en repas.
Accepte les requêtes flexibles de l'application Android (formats string et numériques).
"""

import os
import json
import joblib
import numpy as np
import pandas as pd
from datetime import datetime
from typing import Optional, Any

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field

# ─────────────────────────────────────────────────────────────────────────────
# Paths
# ─────────────────────────────────────────────────────────────────────────────
BASE_DIR = os.path.dirname(os.path.abspath(__file__))
MODEL_PATH = os.path.join(BASE_DIR, "models", "rf_model.joblib")
FEATURE_NAMES_PATH = os.path.join(BASE_DIR, "models", "feature_names.json")

# ─────────────────────────────────────────────────────────────────────────────
# App initialization
# ─────────────────────────────────────────────────────────────────────────────
app = FastAPI(
    title="UniMeal Prediction API",
    description="API de prédiction de la demande en repas — Restaurant Universitaire de Nabeul",
    version="1.1.0",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)

MODEL = None
METADATA = None


def load_model_files():
    global MODEL, METADATA
    if not os.path.exists(MODEL_PATH):
        print(f"⚠️  WARNING: Model not found at {MODEL_PATH}")
        return
    MODEL = joblib.load(MODEL_PATH)
    with open(FEATURE_NAMES_PATH, "r", encoding="utf-8") as f:
        METADATA = json.load(f)
    print(f"✅ Model loaded: {METADATA.get('model_type', 'RandomForestRegressor')}")


@app.on_event("startup")
def startup_event():
    load_model_files()


# ─────────────────────────────────────────────────────────────────────────────
# Pydantic schemas (Ultra-flexible pour accepter le JSON envoyé par l'app Android)
# ─────────────────────────────────────────────────────────────────────────────

class PredictionRequest(BaseModel):
    model_config = {"extra": "allow"}

    day_of_week: Optional[Any] = 1
    month: Optional[Any] = 11
    is_weekend: Optional[Any] = 0
    is_university_holiday: Optional[Any] = 0
    is_special_event: Optional[Any] = 0
    meal_service: Optional[Any] = "lunch"
    menu_category: Optional[Any] = 0
    total_reservations: Optional[Any] = None
    previous_day_attendance: Optional[Any] = None
    previous_week_same_day_attendance: Optional[Any] = None
    average_attendance_last_7_days: Optional[Any] = None
    average_attendance_last_30_days: Optional[Any] = None
    meal_capacity: Optional[Any] = None
    date: Optional[str] = None
    prediction_date: Optional[str] = None


class PredictionResponse(BaseModel):
    predicted_meals: int
    meal_capacity: int
    utilization_percentage: float
    meal_service: str
    prediction_date: str
    model: str
    data_source: str
    recommendation: str
    confidence_note: str


# ─────────────────────────────────────────────────────────────────────────────
# Helper functions
# ─────────────────────────────────────────────────────────────────────────────

def get_defaults() -> dict:
    if METADATA and "dataset_means" in METADATA:
        return METADATA["dataset_means"]
    return {
        "previous_day_attendance": 450,
        "previous_week_same_day_attendance": 450,
        "average_attendance_last_7_days": 450,
        "average_attendance_last_30_days": 450,
    }


def fill_defaults(req: PredictionRequest) -> tuple:
    defaults = get_defaults()

    # Normalisation du service ("lunch" / "dinner" / "déjeuner" / "dîner" / 0 / 1)
    svc = req.meal_service
    if isinstance(svc, str):
        s_lower = svc.lower().strip()
        if "din" in s_lower or "dîn" in s_lower or s_lower == "1":
            service_int = 1
            service_name = "Dîner"
        else:
            service_int = 0
            service_name = "Déjeuner"
    elif isinstance(svc, (int, float)):
        service_int = 1 if int(svc) == 1 else 0
        service_name = "Dîner" if service_int == 1 else "Déjeuner"
    else:
        service_int = 0
        service_name = "Déjeuner"

    # Normalisation de la capacité
    if req.meal_capacity is not None:
        try:
            capacity = int(req.meal_capacity)
        except Exception:
            capacity = 800 if service_int == 0 else 400
    else:
        capacity = 800 if service_int == 0 else 400

    if capacity <= 0:
        capacity = 800 if service_int == 0 else 400

    # Normalisation du jour de la semaine (0=Lundi..4=Vendredi)
    try:
        dow = int(req.day_of_week) if req.day_of_week is not None else 1
        if dow < 0:
            dow = 0
        elif dow > 4:
            dow = 4
    except Exception:
        dow = 1

    # Mois
    try:
        month = int(req.month) if req.month is not None else 11
        if month < 1 or month > 12:
            month = 11
    except Exception:
        month = 11

    # Réservations
    try:
        if req.total_reservations is not None and int(req.total_reservations) > 0:
            reservations = int(req.total_reservations)
        else:
            reservations = int(capacity * 0.75)
    except Exception:
        reservations = int(capacity * 0.75)

    features = {
        "day_of_week": dow,
        "month": month,
        "is_weekend": 1 if req.is_weekend and int(req.is_weekend) == 1 else 0,
        "is_university_holiday": 1 if req.is_university_holiday and int(req.is_university_holiday) == 1 else 0,
        "is_special_event": 1 if req.is_special_event and int(req.is_special_event) == 1 else 0,
        "meal_service": service_int,
        "menu_category": 1 if req.menu_category and int(req.menu_category) == 1 else (1 if dow == 4 else 0),
        "total_reservations": reservations,
        "previous_day_attendance": int(defaults.get("previous_day_attendance", capacity * 0.70)),
        "previous_week_same_day_attendance": int(defaults.get("previous_week_same_day_attendance", capacity * 0.70)),
        "average_attendance_last_7_days": float(defaults.get("average_attendance_last_7_days", capacity * 0.70)),
        "average_attendance_last_30_days": float(defaults.get("average_attendance_last_30_days", capacity * 0.70)),
        "meal_capacity": capacity,
    }

    pred_date = req.date or req.prediction_date or datetime.now().strftime("%Y-%m-%d")
    return features, service_name, pred_date


def build_recommendation(predicted: int, capacity: int, is_holiday: int, is_event: int) -> str:
    pct = (predicted / capacity * 100) if capacity > 0 else 0

    if is_holiday:
        return "🏖️ Période de vacances — Vérifiez si le restaurant est ouvert."

    if is_event:
        prefix = "🎉 Événement spécial — "
    else:
        prefix = ""

    if pct >= 85:
        return f"{prefix}⚠️ Forte demande ({pct:.0f}%) — Préparez la capacité maximale."
    elif pct >= 65:
        return f"{prefix}✅ Demande normale ({pct:.0f}%) — Production standard recommandée."
    else:
        return f"{prefix}📉 Demande modérée ({pct:.0f}%) — Ajustez la production pour limiter le gaspillage."


# ─────────────────────────────────────────────────────────────────────────────
# Endpoints
# ─────────────────────────────────────────────────────────────────────────────

@app.get("/health")
def health_check():
    if MODEL is None:
        load_model_files()
    return {
        "status": "ok",
        "model": "RandomForestRegressor" if MODEL is not None else "not_loaded",
        "model_loaded": MODEL is not None,
        "timestamp": datetime.now().isoformat(),
    }


@app.get("/model-info")
def model_info():
    if MODEL is None:
        load_model_files()
    if METADATA is None:
        raise HTTPException(status_code=503, detail="Model not loaded.")
    return {
        "model_type": METADATA.get("model_type"),
        "n_estimators": METADATA.get("n_estimators"),
        "features": METADATA.get("feature_names"),
        "target": METADATA.get("target"),
        "data_source": "synthetic_demo",
    }


@app.post("/predict", response_model=PredictionResponse)
def predict(request: PredictionRequest):
    global MODEL
    if MODEL is None:
        load_model_files()
    if MODEL is None:
        raise HTTPException(status_code=503, detail="Modèle non chargé.")

    features, service_name, pred_date = fill_defaults(request)
    feature_names = METADATA["feature_names"]

    df = pd.DataFrame([features])[feature_names]
    raw_prediction = MODEL.predict(df)[0]
    predicted_meals = max(0, int(round(raw_prediction)))
    capacity = features["meal_capacity"]
    predicted_meals = min(predicted_meals, capacity)

    utilization_pct = round((predicted_meals / capacity * 100), 1) if capacity > 0 else 0.0

    recommendation = build_recommendation(
        predicted_meals, capacity,
        features["is_university_holiday"],
        features["is_special_event"],
    )

    return PredictionResponse(
        predicted_meals=predicted_meals,
        meal_capacity=capacity,
        utilization_percentage=utilization_pct,
        meal_service=service_name,
        prediction_date=pred_date,
        model="RandomForestRegressor",
        data_source="synthetic_demo",
        recommendation=recommendation,
        confidence_note=(
            "Prédiction basée sur un modèle RandomForest entraîné sur des données de cantine tunisienne (Nabeul)."
        ),
    )


if __name__ == "__main__":
    import uvicorn
    load_model_files()
    uvicorn.run(app, host="0.0.0.0", port=8000)
