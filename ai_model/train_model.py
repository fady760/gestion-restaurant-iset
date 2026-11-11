"""
UniMeal — Meal Demand Prediction Model Training
Restaurant Universitaire de Nabeul

Trains a RandomForestRegressor on the synthetic dataset.
Uses chronological train/validation/test split to avoid temporal data leakage.

Usage:
    python train_model.py

Output:
    models/rf_model.joblib
    models/feature_names.json
    models/training_report.json
"""

import os
import json
import joblib
import pandas as pd
import numpy as np
from sklearn.ensemble import RandomForestRegressor
from sklearn.metrics import mean_absolute_error, mean_squared_error, r2_score

# ─────────────────────────────────────────────────────────────────────────────
# Paths
# ─────────────────────────────────────────────────────────────────────────────
BASE_DIR = os.path.dirname(os.path.abspath(__file__))
DATASET_PATH = os.path.join(BASE_DIR, "dataset", "unimeal_meal_demand.csv")
MODELS_DIR = os.path.join(BASE_DIR, "models")
os.makedirs(MODELS_DIR, exist_ok=True)

MODEL_PATH = os.path.join(MODELS_DIR, "rf_model.joblib")
FEATURE_NAMES_PATH = os.path.join(MODELS_DIR, "feature_names.json")
REPORT_PATH = os.path.join(MODELS_DIR, "training_report.json")

# ─────────────────────────────────────────────────────────────────────────────
# Features used for prediction
# ─────────────────────────────────────────────────────────────────────────────
FEATURE_COLUMNS = [
    "day_of_week",
    "month",
    "is_weekend",
    "is_university_holiday",
    "is_special_event",
    "meal_service",
    "menu_category",
    "total_reservations",
    "previous_day_attendance",
    "previous_week_same_day_attendance",
    "average_attendance_last_7_days",
    "average_attendance_last_30_days",
    "meal_capacity",
]
TARGET_COLUMN = "actual_meals_collected"


def load_and_validate_data() -> pd.DataFrame:
    print(f"Loading dataset from: {DATASET_PATH}")
    if not os.path.exists(DATASET_PATH):
        raise FileNotFoundError(
            f"Dataset not found at {DATASET_PATH}.\n"
            "Run 'python dataset/generate_dataset.py' first."
        )

    df = pd.read_csv(DATASET_PATH, parse_dates=["date"])
    print(f"Loaded {len(df)} rows")

    # Validate required columns
    required = FEATURE_COLUMNS + [TARGET_COLUMN, "date"]
    missing = [c for c in required if c not in df.columns]
    if missing:
        raise ValueError(f"Missing columns in dataset: {missing}")

    # Sort chronologically — CRITICAL for time-series split
    df = df.sort_values("date").reset_index(drop=True)

    # Basic validation
    print(f"Date range: {df['date'].min().date()} → {df['date'].max().date()}")
    print(f"Target range: {df[TARGET_COLUMN].min()} – {df[TARGET_COLUMN].max()}")
    print(f"Null values: {df[FEATURE_COLUMNS + [TARGET_COLUMN]].isnull().sum().sum()}")

    # Fill any nulls with column median (shouldn't happen with synthetic data)
    df[FEATURE_COLUMNS] = df[FEATURE_COLUMNS].fillna(df[FEATURE_COLUMNS].median())

    return df


def chronological_split(df: pd.DataFrame):
    """
    Split data chronologically to prevent temporal leakage.
    Train: first 70%, Validation: next 15%, Test: last 15%
    """
    n = len(df)
    train_end = int(n * 0.70)
    val_end = int(n * 0.85)

    train = df.iloc[:train_end]
    val = df.iloc[train_end:val_end]
    test = df.iloc[val_end:]

    print(f"\nChronological Split:")
    print(f"  Train:      {len(train)} rows  ({train['date'].min().date()} → {train['date'].max().date()})")
    print(f"  Validation: {len(val)} rows  ({val['date'].min().date()} → {val['date'].max().date()})")
    print(f"  Test:       {len(test)} rows  ({test['date'].min().date()} → {test['date'].max().date()})")

    return train, val, test


def evaluate(name: str, y_true, y_pred) -> dict:
    mae = mean_absolute_error(y_true, y_pred)
    rmse = np.sqrt(mean_squared_error(y_true, y_pred))
    r2 = r2_score(y_true, y_pred)
    print(f"  {name:12s} — MAE: {mae:.2f}  |  RMSE: {rmse:.2f}  |  R²: {r2:.4f}")
    return {"mae": round(mae, 4), "rmse": round(rmse, 4), "r2": round(r2, 4)}


def train():
    # 1. Load data
    df = load_and_validate_data()

    # 2. Split chronologically
    train_df, val_df, test_df = chronological_split(df)

    X_train = train_df[FEATURE_COLUMNS]
    y_train = train_df[TARGET_COLUMN]
    X_val = val_df[FEATURE_COLUMNS]
    y_val = val_df[TARGET_COLUMN]
    X_test = test_df[FEATURE_COLUMNS]
    y_test = test_df[TARGET_COLUMN]

    # 3. Train model
    print("\nTraining RandomForestRegressor (n_estimators=200, random_state=42)...")
    model = RandomForestRegressor(
        n_estimators=200,
        max_depth=15,
        min_samples_split=5,
        min_samples_leaf=2,
        max_features="sqrt",
        random_state=42,
        n_jobs=-1,
    )
    model.fit(X_train, y_train)
    print("Training complete!")

    # 4. Evaluate
    print("\nEvaluation Results:")
    train_metrics = evaluate("Train", y_train, model.predict(X_train))
    val_metrics = evaluate("Validation", y_val, model.predict(X_val))
    test_metrics = evaluate("Test", y_test, model.predict(X_test))

    # 5. Feature importance
    importance = dict(zip(FEATURE_COLUMNS, model.feature_importances_.tolist()))
    importance_sorted = dict(sorted(importance.items(), key=lambda x: x[1], reverse=True))
    print("\nTop Feature Importances:")
    for feat, imp in list(importance_sorted.items())[:5]:
        print(f"  {feat}: {imp:.4f}")

    # 6. Compute dataset statistics for API fallback defaults
    dataset_means = df[FEATURE_COLUMNS].mean().round(2).to_dict()

    # 7. Save model
    joblib.dump(model, MODEL_PATH)
    print(f"\n✅ Model saved to: {MODEL_PATH}")

    # 8. Save feature names and metadata
    metadata = {
        "feature_names": FEATURE_COLUMNS,
        "target": TARGET_COLUMN,
        "model_type": "RandomForestRegressor",
        "n_estimators": 200,
        "random_state": 42,
        "train_rows": len(train_df),
        "val_rows": len(val_df),
        "test_rows": len(test_df),
        "feature_importances": importance_sorted,
        "dataset_means": dataset_means,
        "lunch_capacity": 800,
        "dinner_capacity": 400,
    }

    with open(FEATURE_NAMES_PATH, "w", encoding="utf-8") as f:
        json.dump(metadata, f, indent=2, ensure_ascii=False)
    print(f"✅ Feature metadata saved to: {FEATURE_NAMES_PATH}")

    # 9. Training report
    report = {
        "train_metrics": train_metrics,
        "validation_metrics": val_metrics,
        "test_metrics": test_metrics,
        "feature_importances": importance_sorted,
    }
    with open(REPORT_PATH, "w", encoding="utf-8") as f:
        json.dump(report, f, indent=2, ensure_ascii=False)
    print(f"✅ Training report saved to: {REPORT_PATH}")

    return model, metadata


if __name__ == "__main__":
    train()
