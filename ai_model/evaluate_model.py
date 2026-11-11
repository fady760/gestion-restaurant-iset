"""
UniMeal — Model Evaluation & Visualization
Restaurant Universitaire de Nabeul

Loads the trained model and generates evaluation charts:
1. Actual vs Predicted scatter plot
2. Prediction error distribution histogram
3. Feature importance bar chart

Usage:
    python evaluate_model.py

Output:
    results/actual_vs_predicted.png
    results/error_distribution.png
    results/feature_importance.png
"""

import os
import json
import joblib
import pandas as pd
import numpy as np
import matplotlib.pyplot as plt
import matplotlib.ticker as mticker
import seaborn as sns
from sklearn.metrics import mean_absolute_error, mean_squared_error, r2_score

# ─────────────────────────────────────────────────────────────────────────────
# Paths
# ─────────────────────────────────────────────────────────────────────────────
BASE_DIR = os.path.dirname(os.path.abspath(__file__))
DATASET_PATH = os.path.join(BASE_DIR, "dataset", "unimeal_meal_demand.csv")
MODEL_PATH = os.path.join(BASE_DIR, "models", "rf_model.joblib")
FEATURE_NAMES_PATH = os.path.join(BASE_DIR, "models", "feature_names.json")
RESULTS_DIR = os.path.join(BASE_DIR, "results")
os.makedirs(RESULTS_DIR, exist_ok=True)

# Style
sns.set_theme(style="whitegrid", palette="muted")
plt.rcParams.update({"font.size": 11, "axes.titlesize": 13, "figure.dpi": 150})
GREEN = "#2E7D32"
ORANGE = "#E65100"


def load_artifacts():
    if not os.path.exists(MODEL_PATH):
        raise FileNotFoundError(f"Model not found at {MODEL_PATH}. Run train_model.py first.")
    model = joblib.load(MODEL_PATH)

    with open(FEATURE_NAMES_PATH, "r", encoding="utf-8") as f:
        metadata = json.load(f)

    return model, metadata


def load_test_split(feature_names):
    df = pd.read_csv(DATASET_PATH, parse_dates=["date"])
    df = df.sort_values("date").reset_index(drop=True)
    n = len(df)
    test_start = int(n * 0.85)
    test_df = df.iloc[test_start:]
    X_test = test_df[feature_names]
    y_test = test_df["actual_meals_collected"]
    return X_test, y_test, test_df


def plot_actual_vs_predicted(y_true, y_pred):
    fig, ax = plt.subplots(figsize=(8, 7))

    ax.scatter(y_true, y_pred, alpha=0.4, s=15, color=GREEN, label="Prédictions")

    # Perfect prediction line
    lims = [min(y_true.min(), y_pred.min()) - 10,
            max(y_true.max(), y_pred.max()) + 10]
    ax.plot(lims, lims, "r--", linewidth=1.5, label="Prédiction parfaite")

    mae = mean_absolute_error(y_true, y_pred)
    r2 = r2_score(y_true, y_pred)

    ax.set_xlabel("Repas réels collectés")
    ax.set_ylabel("Repas prédits")
    ax.set_title("Actual vs Predicted — Ensemble de test")
    ax.legend()
    ax.text(0.05, 0.92, f"MAE = {mae:.1f}\nR² = {r2:.4f}",
            transform=ax.transAxes,
            bbox=dict(boxstyle="round", facecolor="white", alpha=0.7))

    path = os.path.join(RESULTS_DIR, "actual_vs_predicted.png")
    plt.tight_layout()
    plt.savefig(path)
    plt.close()
    print(f"✅ Saved: {path}")


def plot_error_distribution(y_true, y_pred):
    errors = y_pred - y_true

    fig, ax = plt.subplots(figsize=(9, 5))
    ax.hist(errors, bins=50, color=GREEN, edgecolor="white", alpha=0.85)
    ax.axvline(0, color="red", linestyle="--", linewidth=1.5, label="Erreur nulle")
    ax.axvline(errors.mean(), color=ORANGE, linestyle="-.", linewidth=1.5,
               label=f"Moyenne = {errors.mean():.1f}")

    ax.set_xlabel("Erreur de prédiction (prédit − réel)")
    ax.set_ylabel("Fréquence")
    ax.set_title("Distribution des erreurs de prédiction")
    ax.legend()
    ax.yaxis.set_major_formatter(mticker.FuncFormatter(lambda x, _: f"{int(x):,}"))

    path = os.path.join(RESULTS_DIR, "error_distribution.png")
    plt.tight_layout()
    plt.savefig(path)
    plt.close()
    print(f"✅ Saved: {path}")


def plot_feature_importance(metadata):
    importances = metadata["feature_importances"]
    features = list(importances.keys())
    values = list(importances.values())

    # French labels
    labels_fr = {
        "day_of_week": "Jour de la semaine",
        "month": "Mois",
        "is_weekend": "Weekend",
        "is_university_holiday": "Vacances universitaires",
        "is_special_event": "Événement spécial",
        "meal_service": "Service (déjeuner/dîner)",
        "menu_category": "Catégorie menu",
        "total_reservations": "Total réservations",
        "previous_day_attendance": "Fréquentation J−1",
        "previous_week_same_day_attendance": "Fréquentation semaine préc.",
        "average_attendance_last_7_days": "Moyenne 7 jours",
        "average_attendance_last_30_days": "Moyenne 30 jours",
        "meal_capacity": "Capacité du repas",
    }
    labels = [labels_fr.get(f, f) for f in features]

    colors = [GREEN if v >= max(values) * 0.5 else "#81C784" for v in values]

    fig, ax = plt.subplots(figsize=(10, 6))
    bars = ax.barh(labels, values, color=colors, edgecolor="white")
    ax.bar_label(bars, fmt="%.3f", padding=4, fontsize=9)
    ax.set_xlabel("Importance (Gini)")
    ax.set_title("Importance des variables — RandomForestRegressor")
    ax.invert_yaxis()

    path = os.path.join(RESULTS_DIR, "feature_importance.png")
    plt.tight_layout()
    plt.savefig(path)
    plt.close()
    print(f"✅ Saved: {path}")


def evaluate():
    print("Loading model and metadata...")
    model, metadata = load_artifacts()
    feature_names = metadata["feature_names"]

    print("Loading test split...")
    X_test, y_test, _ = load_test_split(feature_names)

    y_pred = model.predict(X_test)

    mae = mean_absolute_error(y_test, y_pred)
    rmse = np.sqrt(mean_squared_error(y_test, y_pred))
    r2 = r2_score(y_test, y_pred)

    print(f"\nTest Set Metrics:")
    print(f"  MAE:  {mae:.2f} repas")
    print(f"  RMSE: {rmse:.2f} repas")
    print(f"  R²:   {r2:.4f}")

    print("\nGenerating plots...")
    plot_actual_vs_predicted(y_test.values, y_pred)
    plot_error_distribution(y_test.values, y_pred)
    plot_feature_importance(metadata)

    print(f"\n✅ All evaluation plots saved to: {RESULTS_DIR}")


if __name__ == "__main__":
    evaluate()
